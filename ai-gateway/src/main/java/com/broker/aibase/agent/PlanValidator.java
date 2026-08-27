package com.broker.aibase.agent;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.broker.aibase.ontology.ProcessOntology;
import com.broker.aibase.plan.PlanJson;
import com.broker.aibase.plan.PlanJson.ApiCall;
import com.broker.aibase.plan.PlanJson.Node;
import com.broker.aibase.plan.PlanJson.Step;
import com.broker.aibase.plan.ValueSource;
import com.broker.aibase.registry.NodeContract;
import com.broker.aibase.registry.NodeContractRegistry;

@Component
public class PlanValidator {

    private final NodeContractRegistry registry;

    public PlanValidator(NodeContractRegistry registry) {
        this.registry = registry;
    }

    public PlanJson validateAndNormalize(PlanJson draft, ProcessOntology ontology, List<MissingItem> missing) {
        PlanJson plan = draft == null ? new PlanJson() : draft;
        if (plan.getConstraints() == null || plan.getConstraints().isEmpty()) {
            plan.setConstraints(new ArrayList<>(ontology.getConstraints()));
        }

        Map<String, Node> nodes = new LinkedHashMap<>();
        for (Step step : plan.getSteps()) {
            Iterator<ApiCall> iterator = step.getApiCalls().iterator();
            while (iterator.hasNext()) {
                ApiCall call = iterator.next();
                var contract = registry.find(call.getNodeId());
                if (contract.isEmpty() || !registry.hasEndpoint(call.getNodeId(), call.getEndpointAlias())) {
                    iterator.remove();
                    missing.add(new MissingItem("node_contract",
                            call.getNodeId() + "." + call.getEndpointAlias(),
                            "stripped: node/endpoint not in registry"));
                    continue;
                }
                NodeContract node = contract.get();
                call.setProtocol(node.getProtocol());
                if (call.getParams() != null) {
                    call.getParams().values().forEach(binding -> {
                        if (binding.getValueSource() == null || !ValueSource.known(binding.getValueSource())) {
                            binding.setValueSource(ValueSource.NODE_CONTRACT);
                        }
                    });
                }
                nodes.putIfAbsent(node.getNodeId(), toNode(node));
            }
            if (step.getAction() != null && step.getAction().getNodes() != null) {
                step.getAction().getNodes().removeIf(nodeId -> registry.find(nodeId).isEmpty());
                step.getAction().getNodes().forEach(nodeId ->
                        registry.find(nodeId).ifPresent(contract -> nodes.putIfAbsent(nodeId, toNode(contract))));
            }
        }
        plan.setNodes(new ArrayList<>(nodes.values()));
        plan.setRequiredMissingInfo(missing.stream().map(MissingItem::asText).distinct().toList());
        return plan;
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
}
