package com.broker.aibase.agent;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.broker.aibase.config.AiBaseProperties;
import com.broker.aibase.evidence.EvidenceChunk;
import com.broker.aibase.explain.ExplanationWriter;
import com.broker.aibase.ontology.ProcessOntology;
import com.broker.aibase.plan.Citation;
import com.broker.aibase.plan.PlanJson;
import com.broker.aibase.plan.PlanJson.Step;
import com.broker.aibase.plan.PlanMeta;

@Component
public class AgentControlLoop {

    private final ScenarioRouter scenarioRouter;
    private final OntologyAdapter ontologyAdapter;
    private final EvidenceRetriever evidenceRetriever;
    private final Planner planner;
    private final Reflector reflector;
    private final ReRetrievalPlanner reRetrievalPlanner;
    private final PlanValidator planValidator;
    private final ExplanationWriter explanationWriter;
    private final AiBaseProperties properties;

    public AgentControlLoop(
            ScenarioRouter scenarioRouter,
            OntologyAdapter ontologyAdapter,
            EvidenceRetriever evidenceRetriever,
            Planner planner,
            Reflector reflector,
            ReRetrievalPlanner reRetrievalPlanner,
            PlanValidator planValidator,
            ExplanationWriter explanationWriter,
            AiBaseProperties properties) {
        this.scenarioRouter = scenarioRouter;
        this.ontologyAdapter = ontologyAdapter;
        this.evidenceRetriever = evidenceRetriever;
        this.planner = planner;
        this.reflector = reflector;
        this.reRetrievalPlanner = reRetrievalPlanner;
        this.planValidator = planValidator;
        this.explanationWriter = explanationWriter;
        this.properties = properties;
    }

    public ControlResult run(String userQuery, String conversation, String explicitScenario, String explicitEnv) {
        long started = System.nanoTime();
        ScenarioDecision decision = scenarioRouter.route(userQuery, conversation, explicitScenario, explicitEnv);
        ProcessOntology ontology = ontologyAdapter.load(decision.scenario());
        List<EvidenceChunk> evidence = new ArrayList<>();
        PlanJson draft = new PlanJson();
        List<MissingItem> missing = new ArrayList<>();
        int roundsUsed = 0;
        String stopReason = "max_rounds_reached";
        int maxRounds = Math.max(1, properties.getMaxRounds());

        for (int round = 1; round <= maxRounds; round++) {
            if (elapsedMs(started) >= properties.getTimeBudgetMs()) {
                stopReason = "time_budget_exceeded";
                break;
            }
            roundsUsed = round;
            String query = round == 1
                    ? reRetrievalPlanner.initialQuery(userQuery, decision, ontology)
                    : reRetrievalPlanner.rewrite(userQuery, decision, ontology, missing);
            merge(evidence, evidenceRetriever.retrieve(query, decision, missing));
            draft = planner.plan(userQuery, decision, ontology, evidence);
            missing = new ArrayList<>(reflector.reflect(draft, ontology, evidence));
            if (missing.isEmpty()) {
                stopReason = "preconditions_and_api_fields_covered";
                break;
            }
        }

        List<MissingItem> residual = new ArrayList<>(missing);
        PlanJson plan = planValidator.validateAndNormalize(draft, ontology, residual);
        PlanMeta meta = new PlanMeta();
        meta.setScenario(decision.scenario());
        meta.setEnvironment(decision.environment());
        meta.setGoal(decision.goal());
        meta.setRoundsUsed(roundsUsed);
        meta.setStopReason(stopReason);
        meta.setTimeBudgetMs(properties.getTimeBudgetMs());
        meta.setEvidenceCoverage(reflector.coverage(ontology, evidence));
        meta.setMissingItems(residual.stream().map(MissingItem::asText).toList());

        ControlResult result = new ControlResult(
                decision,
                plan,
                meta,
                citations(plan, evidence),
                List.copyOf(evidence),
                List.copyOf(residual),
                "");
        return new ControlResult(
                result.decision(),
                result.plan(),
                result.meta(),
                result.citations(),
                result.evidence(),
                result.missingItems(),
                explanationWriter.write(result));
    }

    private static long elapsedMs(long startedNanos) {
        return (System.nanoTime() - startedNanos) / 1_000_000L;
    }

    private static void merge(List<EvidenceChunk> into, List<EvidenceChunk> extra) {
        Map<String, EvidenceChunk> map = new LinkedHashMap<>();
        for (EvidenceChunk chunk : into) {
            map.put(chunk.getEvidenceId(), chunk);
        }
        if (extra != null) {
            for (EvidenceChunk chunk : extra) {
                map.putIfAbsent(chunk.getEvidenceId(), chunk);
            }
        }
        into.clear();
        into.addAll(map.values());
    }

    private static List<Citation> citations(PlanJson plan, List<EvidenceChunk> evidence) {
        List<Citation> citations = new ArrayList<>();
        for (EvidenceChunk chunk : evidence) {
            Citation citation = new Citation();
            citation.setEvidenceId(chunk.getEvidenceId());
            citation.setTitle(chunk.getTitle());
            List<String> usedFor = new ArrayList<>();
            for (Step step : plan.getSteps()) {
                if (Planner.coversStep(List.of(chunk), stepDef(step))) {
                    usedFor.add(step.getStepId());
                }
            }
            if (usedFor.isEmpty() && stepLike(chunk, plan)) {
                usedFor.add("plan");
            }
            citation.setUsedFor(usedFor);
            citations.add(citation);
        }
        return citations;
    }

    private static com.broker.aibase.ontology.ProcessOntology.StepDefinition stepDef(Step step) {
        var def = new com.broker.aibase.ontology.ProcessOntology.StepDefinition();
        def.setStepId(step.getStepId());
        def.setCatalogId(step.getCatalogId());
        def.setGoal(step.getGoal());
        return def;
    }

    private static boolean stepLike(EvidenceChunk chunk, PlanJson plan) {
        String blob = chunk.blob();
        return plan.getSteps().stream().anyMatch(step ->
                (step.getCatalogId() != null && blob.contains(step.getCatalogId().toLowerCase()))
                        || (step.getGoal() != null && blob.contains(step.getGoal().toLowerCase())));
    }
}
