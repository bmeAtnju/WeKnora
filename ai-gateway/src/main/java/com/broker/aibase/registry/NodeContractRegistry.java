package com.broker.aibase.registry;

import java.io.IOException;
import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;

@Component
public class NodeContractRegistry {

    private final Map<String, NodeContract> nodes = new LinkedHashMap<>();

    @Autowired
    public NodeContractRegistry() {
        this(loadDefault());
    }

    public NodeContractRegistry(List<NodeContract> contracts) {
        for (NodeContract contract : contracts) {
            if (contract != null && contract.getNodeId() != null) {
                nodes.put(contract.getNodeId(), contract);
            }
        }
    }

    public Optional<NodeContract> find(String nodeId) {
        return Optional.ofNullable(nodes.get(nodeId));
    }

    public NodeContract require(String nodeId) {
        return find(nodeId).orElseThrow(() -> new IllegalArgumentException("Unknown node " + nodeId));
    }

    public boolean hasEndpoint(String nodeId, String alias) {
        return find(nodeId).map(node -> node.endpoint(alias) != null).orElse(false);
    }

    public List<NodeContract> all() {
        return List.copyOf(nodes.values());
    }

    private static List<NodeContract> loadDefault() {
        try (InputStream in = new ClassPathResource("registry/node-contracts.yaml").getInputStream()) {
            ObjectMapper yaml = new ObjectMapper(new YAMLFactory());
            File file = yaml.readValue(in, File.class);
            return file.nodes == null ? List.of() : file.nodes;
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to load node contract registry", ex);
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    static class File {
        public List<NodeContract> nodes;
    }
}
