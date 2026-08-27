package com.broker.aibase.registry;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class NodeContractRegistryTest {

    private final NodeContractRegistry registry = new NodeContractRegistry();

    @Test
    void loadsReleaseOrchestratorContract() {
        NodeContract node = registry.require("NODE_RELEASE_ORCHESTRATOR");
        assertThat(node.getProtocol()).isEqualTo("grpc");
        assertThat(node.getIp()).startsWith("10.");
        assertThat(registry.hasEndpoint("NODE_RELEASE_ORCHESTRATOR", "release.start")).isTrue();
        assertThat(node.endpoint("release.start").getParams())
                .extracting(NodeContract.Param::getName)
                .contains("env", "version", "canaryEnabled");
    }
}
