package com.broker.aibase.agent;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.broker.aibase.ontology.ProcessOntology;
import com.broker.aibase.ontology.ProcessOntology.StepDefinition;

@Component
public class ReRetrievalPlanner {

    public String initialQuery(String userQuery, ScenarioDecision decision, ProcessOntology ontology) {
        List<String> parts = new ArrayList<>();
        parts.add(userQuery);
        parts.add(decision.scenario().id());
        parts.add(decision.goal());
        ontology.getSteps().stream().map(StepDefinition::getCatalogId).forEach(parts::add);
        return join(parts);
    }

    public String rewrite(String userQuery, ScenarioDecision decision, ProcessOntology ontology, List<MissingItem> missing) {
        Set<String> parts = new LinkedHashSet<>();
        parts.add(userQuery);
        parts.add(decision.scenario().id());
        if (missing == null || missing.isEmpty()) {
            parts.add("回滚");
            parts.add("验证");
            parts.add("失败处理");
        } else {
            for (MissingItem item : missing) {
                parts.add(item.key());
                parts.add(item.type());
                parts.add(item.reason());
            }
        }
        ontology.requiredSteps().stream()
                .map(StepDefinition::getCatalogId)
                .forEach(parts::add);
        return join(parts);
    }

    private static String join(Iterable<String> parts) {
        return java.util.stream.StreamSupport.stream(parts.spliterator(), false)
                .filter(part -> part != null && !part.isBlank())
                .map(part -> part.toLowerCase(Locale.ROOT).trim())
                .collect(Collectors.joining(" "));
    }
}
