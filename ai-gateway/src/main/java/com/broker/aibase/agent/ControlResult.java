package com.broker.aibase.agent;

import java.util.List;

import com.broker.aibase.evidence.EvidenceChunk;
import com.broker.aibase.plan.Citation;
import com.broker.aibase.plan.PlanJson;
import com.broker.aibase.plan.PlanMeta;

public record ControlResult(
        ScenarioDecision decision,
        PlanJson plan,
        PlanMeta meta,
        List<Citation> citations,
        List<EvidenceChunk> evidence,
        List<MissingItem> missingItems,
        String assistantMessage) {
}
