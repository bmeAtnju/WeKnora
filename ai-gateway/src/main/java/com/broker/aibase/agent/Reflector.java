package com.broker.aibase.agent;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Component;

import com.broker.aibase.config.AiBaseProperties;
import com.broker.aibase.evidence.EvidenceChunk;
import com.broker.aibase.ontology.ProcessOntology;
import com.broker.aibase.ontology.ProcessOntology.EndpointRef;
import com.broker.aibase.ontology.ProcessOntology.FieldRef;
import com.broker.aibase.ontology.ProcessOntology.StepDefinition;
import com.broker.aibase.plan.PlanJson;
import com.broker.aibase.plan.PlanJson.ApiCall;
import com.broker.aibase.plan.PlanJson.Step;
import com.broker.aibase.registry.NodeContract.Endpoint;
import com.broker.aibase.registry.NodeContract.Param;
import com.broker.aibase.registry.NodeContractRegistry;

@Component
public class Reflector {

    private final NodeContractRegistry registry;
    private final AiBaseProperties properties;

    public Reflector(NodeContractRegistry registry, AiBaseProperties properties) {
        this.registry = registry;
        this.properties = properties;
    }

    public List<MissingItem> reflect(PlanJson draft, ProcessOntology ontology, List<EvidenceChunk> evidence) {
        List<MissingItem> missing = new ArrayList<>();
        if (draft == null) {
            missing.add(new MissingItem("plan", "plan_json", "plan draft is empty"));
            return missing;
        }
        List<EvidenceChunk> safeEvidence = evidence == null ? List.of() : evidence;
        int required = 0;
        int covered = 0;

        for (StepDefinition def : ontology.getSteps()) {
            Step step = findStep(draft, def.getStepId());
            if (step == null) {
                if (def.isRequired()) {
                    missing.add(new MissingItem("step", def.getCatalogId(), "required step missing from draft"));
                }
                continue;
            }
            boolean stepCovered = Planner.coversStep(safeEvidence, def);
            if (def.isRequired()) {
                required++;
                if (stepCovered) {
                    covered++;
                }
            }
            for (FieldRef pre : def.getPreconditions()) {
                if (!pre.isRequired()) {
                    continue;
                }
                boolean present = step.getPreconditions().stream()
                        .anyMatch(item -> pre.getField().equals(item.getField()));
                if (!present) {
                    missing.add(new MissingItem("precondition", def.getStepId() + "." + pre.getField(),
                            "required precondition is absent"));
                } else if (!stepCovered && !Planner.coversToken(safeEvidence, pre.getField())) {
                    missing.add(new MissingItem("precondition", def.getStepId() + "." + pre.getField(),
                            "no evidence covering this precondition"));
                }
            }
            if (def.isRequired() && (step.getValidation() == null || step.getValidation().getChecks().isEmpty())
                    && !def.getValidation().isEmpty()) {
                missing.add(new MissingItem("validation", def.getStepId(), "required validation checks are missing"));
            }
            if (step.getFailurePolicy() == null || step.getFailurePolicy().getOnFailure() == null) {
                missing.add(new MissingItem("failurePolicy", def.getStepId(), "failure policy is missing"));
            }
            for (EndpointRef ref : def.getEndpoints()) {
                if (!registry.find(ref.getNodeId()).isPresent()) {
                    missing.add(new MissingItem("node_contract", ref.getNodeId(), "node is not in the registry"));
                    continue;
                }
                ApiCall call = step.getApiCalls().stream()
                        .filter(item -> ref.getNodeId().equals(item.getNodeId())
                                && ref.getEndpointAlias().equals(item.getEndpointAlias()))
                        .findFirst()
                        .orElse(null);
                if (call == null) {
                    missing.add(new MissingItem("api_field", ref.getNodeId() + "." + ref.getEndpointAlias(),
                            "endpoint is not present in the draft"));
                    continue;
                }
                Endpoint endpoint = registry.require(ref.getNodeId()).endpoint(ref.getEndpointAlias());
                if (endpoint == null) {
                    missing.add(new MissingItem("node_contract", ref.getNodeId() + "." + ref.getEndpointAlias(),
                            "endpoint alias is not registered"));
                    continue;
                }
                for (Param param : endpoint.getParams()) {
                    if (param.isRequired() && !call.getParams().containsKey(param.getName())) {
                        missing.add(new MissingItem("api_field",
                                ref.getNodeId() + "." + ref.getEndpointAlias() + "." + param.getName(),
                                "required param binding is missing"));
                    }
                }
            }
        }

        double coverage = required == 0 ? 1.0 : (double) covered / required;
        if (coverage + 1e-9 < properties.getCoverageThreshold()) {
            missing.add(new MissingItem("evidence_coverage", "critical_steps",
                    String.format(Locale.ROOT, "coverage %.2f below threshold %.2f",
                            coverage, properties.getCoverageThreshold())));
        }
        return missing;
    }

    public double coverage(ProcessOntology ontology, List<EvidenceChunk> evidence) {
        List<StepDefinition> required = ontology.requiredSteps();
        if (required.isEmpty()) {
            return 1.0;
        }
        long covered = required.stream().filter(def -> Planner.coversStep(evidence, def)).count();
        return (double) covered / required.size();
    }

    private static Step findStep(PlanJson draft, String stepId) {
        return draft.getSteps().stream()
                .filter(step -> stepId.equals(step.getStepId()))
                .findFirst()
                .orElse(null);
    }
}
