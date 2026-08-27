package com.broker.aibase.agent;

import java.util.List;

import com.broker.aibase.evidence.EvidenceChunk;

public interface EvidenceRetriever {

    List<EvidenceChunk> retrieve(String query, ScenarioDecision decision, List<MissingItem> missingItems);
}
