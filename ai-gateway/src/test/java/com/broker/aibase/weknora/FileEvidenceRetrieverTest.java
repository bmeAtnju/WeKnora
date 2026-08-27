package com.broker.aibase.weknora;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.broker.aibase.agent.ScenarioDecision;
import com.broker.aibase.evidence.EvidenceChunk;
import com.broker.aibase.ontology.Scenario;

class FileEvidenceRetrieverTest {

    private final FileEvidenceRetriever retriever = new FileEvidenceRetriever();

    @Test
    void loadsBundledReleaseRunbook() {
        List<EvidenceChunk> chunks = retriever.retrieve(
                "发布编排 release.start",
                new ScenarioDecision(Scenario.RELEASE, "prod", "发布", 1.0, true),
                List.of());
        assertThat(chunks).isNotEmpty();
        assertThat(chunks.get(0).getProcessStepTags()).contains("release.orchestrate");
        assertThat(chunks.get(0).getNodeTags()).contains("NODE_RELEASE_ORCHESTRATOR");
        assertThat(chunks.get(0).getContent()).contains("release.start");
    }
}
