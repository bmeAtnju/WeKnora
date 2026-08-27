package com.broker.aibase.agent;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Component;

import com.broker.aibase.evidence.EvidenceChunk;
import com.broker.aibase.ontology.ProcessOntology;
import com.broker.aibase.ontology.ProcessOntology.CheckRef;
import com.broker.aibase.ontology.ProcessOntology.EndpointRef;
import com.broker.aibase.ontology.ProcessOntology.FieldRef;
import com.broker.aibase.ontology.ProcessOntology.StepDefinition;
import com.broker.aibase.plan.PlanJson;
import com.broker.aibase.plan.PlanJson.Action;
import com.broker.aibase.plan.PlanJson.ApiCall;
import com.broker.aibase.plan.PlanJson.Check;
import com.broker.aibase.plan.PlanJson.Detail;
import com.broker.aibase.plan.PlanJson.FailurePolicy;
import com.broker.aibase.plan.PlanJson.FieldSource;
import com.broker.aibase.plan.PlanJson.Node;
import com.broker.aibase.plan.PlanJson.ParamBinding;
import com.broker.aibase.plan.PlanJson.RetryBinding;
import com.broker.aibase.plan.PlanJson.Rollback;
import com.broker.aibase.plan.PlanJson.Step;
import com.broker.aibase.plan.PlanJson.Validation;
import com.broker.aibase.plan.ValueSource;
import com.broker.aibase.registry.NodeContract;
import com.broker.aibase.registry.NodeContract.Endpoint;
import com.broker.aibase.registry.NodeContract.Param;
import com.broker.aibase.registry.NodeContractRegistry;

@Component
public class Planner {

    private final NodeContractRegistry registry;

    public Planner(NodeContractRegistry registry) {
        this.registry = registry;
    }

    public PlanJson plan(String userQuery, ScenarioDecision decision, ProcessOntology ontology, List<EvidenceChunk> evidence) {
        PlanJson plan = new PlanJson();
        plan.setConstraints(new ArrayList<>(ontology.getConstraints()));
        Set<String> usedNodes = new LinkedHashSet<>();
        List<EvidenceChunk> safeEvidence = evidence == null ? List.of() : evidence;

        for (StepDefinition def : ontology.getSteps()) {
            Step step = new Step();
            step.setStepId(def.getStepId());
            step.setCatalogId(def.getCatalogId());
            step.setGoal(def.getGoal());
            boolean stepCovered = coversStep(safeEvidence, def);

            for (FieldRef pre : def.getPreconditions()) {
                String source = stepCovered || coversToken(safeEvidence, pre.getField())
                        ? ValueSource.EVIDENCE
                        : ValueSource.USER_OR_CONTEXT;
                step.getPreconditions().add(new FieldSource(pre.getField(), source));
            }

            Action action = new Action();
            action.setType(def.getAction().getType());
            if (def.getAction().getNodes() != null && !def.getAction().getNodes().isEmpty()) {
                action.setNodes(new ArrayList<>(def.getAction().getNodes()));
                usedNodes.addAll(def.getAction().getNodes());
            }
            if (def.getAction().getDetails() != null && !def.getAction().getDetails().isBlank()) {
                action.setDetails(List.of(new Detail(
                        def.getAction().getDetails(),
                        stepCovered ? ValueSource.EVIDENCE : ValueSource.PLAN_DEFAULTS)));
            }
            step.setAction(action);

            for (EndpointRef ref : def.getEndpoints()) {
                registry.find(ref.getNodeId()).ifPresent(contract -> {
                    Endpoint endpoint = contract.endpoint(ref.getEndpointAlias());
                    if (endpoint == null) {
                        return;
                    }
                    usedNodes.add(contract.getNodeId());
                    step.getApiCalls().add(toApiCall(contract, endpoint, userQuery, decision));
                });
            }

            if (!def.getValidation().isEmpty()) {
                Validation validation = new Validation();
                for (CheckRef check : def.getValidation()) {
                    String source = coversToken(safeEvidence, check.getCheckField()) || stepCovered
                            ? ValueSource.EVIDENCE
                            : ValueSource.PLAN_DEFAULTS;
                    validation.getChecks().add(new Check(check.getCheckField(), check.getExpected(), source));
                }
                step.setValidation(validation);
            }

            FailurePolicy failure = new FailurePolicy();
            failure.setOnFailure(def.getFailurePolicy().getOnFailure());
            failure.setSource(stepCovered ? ValueSource.EVIDENCE : ValueSource.PLAN_DEFAULTS);
            if (def.getFailurePolicy().getRollbackSteps() != null
                    && !def.getFailurePolicy().getRollbackSteps().isEmpty()) {
                Rollback rollback = new Rollback();
                rollback.setSuggestedSteps(new ArrayList<>(def.getFailurePolicy().getRollbackSteps()));
                failure.setRollback(rollback);
            }
            step.setFailurePolicy(failure);
            plan.getSteps().add(step);
        }

        for (String nodeId : usedNodes) {
            registry.find(nodeId).ifPresent(contract -> plan.getNodes().add(toNode(contract)));
        }
        return plan;
    }

    private static ApiCall toApiCall(NodeContract contract, Endpoint endpoint, String userQuery, ScenarioDecision decision) {
        ApiCall call = new ApiCall();
        call.setNodeId(contract.getNodeId());
        call.setProtocol(contract.getProtocol());
        call.setEndpointAlias(endpoint.getAlias());
        Map<String, ParamBinding> params = new LinkedHashMap<>();
        for (Param param : endpoint.getParams()) {
            String source = param.getPreferredSource();
            if (!ValueSource.known(source)) {
                source = ValueSource.USER_OR_CONTEXT;
            }
            String fieldKey = param.getFieldKey() == null || param.getFieldKey().isBlank()
                    ? param.getName()
                    : param.getFieldKey();
            if ("env".equals(fieldKey) && decision.environment() != null && !decision.environment().isBlank()) {
                source = ValueSource.USER_OR_CONTEXT;
            }
            if ("releaseVersion".equals(fieldKey) && userQuery != null && userQuery.matches("(?s).*\\d+.*")) {
                source = ValueSource.USER;
            }
            params.put(param.getName(), new ParamBinding(source, fieldKey));
        }
        call.setParams(params);
        if (contract.getTimeoutsMs() != null) {
            call.setTimeoutsMs(new ParamBinding(ValueSource.NODE_CONTRACT, "timeoutsMs"));
        }
        if (contract.getRetries() != null) {
            RetryBinding retries = new RetryBinding();
            retries.setMax(new ParamBinding(ValueSource.NODE_CONTRACT, "retries.max"));
            retries.setBackoffMs(new ParamBinding(ValueSource.NODE_CONTRACT, "retries.backoffMs"));
            call.setRetries(retries);
        }
        if (endpoint.getIdempotencyFieldKey() != null && !endpoint.getIdempotencyFieldKey().isBlank()) {
            String source = endpoint.getIdempotencySource();
            if (!ValueSource.known(source)) {
                source = ValueSource.ARTIFACT_OR_EVIDENCE;
            }
            call.setIdempotencyKey(new ParamBinding(source, endpoint.getIdempotencyFieldKey()));
        }
        return call;
    }

    private static Node toNode(NodeContract contract) {
        Node node = new Node();
        node.setNodeId(contract.getNodeId());
        node.setDisplayName(contract.getNodeName());
        node.setIp(contract.getIp());
        node.setProtocol(contract.getProtocol());
        node.setSource("node_contract_registry");
        return node;
    }

    static boolean coversStep(List<EvidenceChunk> evidence, StepDefinition def) {
        if (evidence.isEmpty()) {
            return false;
        }
        String catalog = def.getCatalogId() == null ? "" : def.getCatalogId().toLowerCase(Locale.ROOT);
        for (EvidenceChunk chunk : evidence) {
            if (chunk.getProcessStepTags().stream().anyMatch(tag -> tag.equalsIgnoreCase(def.getCatalogId()))) {
                return true;
            }
            if (!catalog.isEmpty() && chunk.blob().contains(catalog)) {
                return true;
            }
        }
        return false;
    }

    static boolean coversToken(List<EvidenceChunk> evidence, String token) {
        if (token == null || token.isBlank()) {
            return false;
        }
        String needle = token.toLowerCase(Locale.ROOT);
        for (EvidenceChunk chunk : evidence) {
            if (chunk.blob().contains(needle)) {
                return true;
            }
        }
        return false;
    }
}
