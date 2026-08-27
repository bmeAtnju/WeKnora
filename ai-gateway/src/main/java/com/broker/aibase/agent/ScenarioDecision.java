package com.broker.aibase.agent;

import com.broker.aibase.ontology.Scenario;

public record ScenarioDecision(
        Scenario scenario,
        String environment,
        String goal,
        double confidence,
        boolean explicit) {
}
