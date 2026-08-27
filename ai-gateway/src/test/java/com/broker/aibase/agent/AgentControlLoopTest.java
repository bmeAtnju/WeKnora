package com.broker.aibase.agent;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.broker.aibase.config.AiBaseProperties;
import com.broker.aibase.explain.ExplanationWriter;
import com.broker.aibase.ontology.OntologyRepository;
import com.broker.aibase.ontology.Scenario;
import com.broker.aibase.plan.PlanJson;
import com.broker.aibase.plan.ValueSource;
import com.broker.aibase.registry.NodeContractRegistry;
import com.broker.aibase.weknora.FileEvidenceRetriever;

class AgentControlLoopTest {

    private final AgentControlLoop loop = newLoop();

    @Test
    void releasePlanBindsRegistryEndpointsAndSources() {
        ControlResult result = loop.run("生产环境发布版本 1.2.3", "", "release", "prod");
        assertThat(result.decision().scenario()).isEqualTo(Scenario.RELEASE);
        assertThat(result.plan().getSteps()).extracting(PlanJson.Step::getStepId)
                .contains("S1", "S2", "S3", "S4", "S5");
        assertThat(result.plan().getNodes()).extracting(PlanJson.Node::getNodeId)
                .contains("NODE_RELEASE_ORCHESTRATOR", "NODE_HEALTH_PROBE");
        PlanJson.ApiCall start = result.plan().getSteps().stream()
                .flatMap(step -> step.getApiCalls().stream())
                .filter(call -> "release.start".equals(call.getEndpointAlias()))
                .findFirst()
                .orElseThrow();
        assertThat(start.getProtocol()).isEqualTo("grpc");
        assertThat(start.getParams()).containsKeys("env", "version", "canaryEnabled");
        assertThat(start.getParams().get("env").getValueSource()).isEqualTo(ValueSource.USER_OR_CONTEXT);
        assertThat(start.getParams().get("version").getValueSource()).isEqualTo(ValueSource.USER);
        assertThat(start.getParams().get("version").getFieldKey()).isEqualTo("releaseVersion");
        assertThat(start.getIdempotencyKey().getFieldKey()).isEqualTo("release_ticket.id");
        assertThat(result.meta().getStopReason()).isEqualTo("preconditions_and_api_fields_covered");
        assertThat(result.meta().getRoundsUsed()).isBetween(1, 2);
        assertThat(result.plan().getRequiredMissingInfo()).isEmpty();
        assertThat(result.assistantMessage()).contains("release");
    }

    @Test
    void troubleshootPlanIncludesHealthProbeContracts() {
        ControlResult result = loop.run("交易网关超时告警，请排障", "", null, "prod");
        assertThat(result.decision().scenario()).isEqualTo(Scenario.TROUBLESHOOT);
        assertThat(result.plan().getSteps()).extracting(PlanJson.Step::getCatalogId)
                .contains("troubleshoot.health_check", "troubleshoot.closeout");
        assertThat(result.plan().getNodes()).extracting(PlanJson.Node::getNodeId)
                .contains("NODE_TRADE_GATEWAY", "NODE_MATCHING_ENGINE");
        assertThat(result.meta().getEvidenceCoverage()).isGreaterThanOrEqualTo(0.8);
    }

    @Test
    void configChangePlanUsesConfigApplier() {
        ControlResult result = loop.run("测试环境配置变更，调整限流开关", "", "config_change", "test");
        assertThat(result.decision().scenario()).isEqualTo(Scenario.CONFIG_CHANGE);
        assertThat(result.plan().getSteps().stream()
                .flatMap(step -> step.getApiCalls().stream())
                .map(PlanJson.ApiCall::getEndpointAlias)
                .toList()).contains("config.apply");
        assertThat(result.plan().getConstraints()).isNotEmpty();
        assertThat(result.citations()).isNotEmpty();
    }

    @Test
    void unknownNodeIsNotEmitted() {
        ControlResult result = loop.run("发布", "", "release", "prod");
        assertThat(result.plan().getNodes()).extracting(PlanJson.Node::getNodeId)
                .doesNotContain("NODE_DOES_NOT_EXIST");
        result.plan().getSteps().forEach(step ->
                step.getApiCalls().forEach(call ->
                        assertThat(List.of(
                                "NODE_RELEASE_ORCHESTRATOR",
                                "NODE_HEALTH_PROBE",
                                "NODE_CONFIG_APPLIER",
                                "NODE_TRADE_GATEWAY",
                                "NODE_MATCHING_ENGINE")).contains(call.getNodeId())));
    }

    private static AgentControlLoop newLoop() {
        AiBaseProperties properties = new AiBaseProperties();
        NodeContractRegistry registry = new NodeContractRegistry();
        OntologyRepository ontologyRepository = new OntologyRepository();
        FileEvidenceRetriever files = new FileEvidenceRetriever();
        return new AgentControlLoop(
                new ScenarioRouter(),
                new OntologyAdapter(ontologyRepository),
                files,
                new Planner(registry),
                new Reflector(registry, properties),
                new ReRetrievalPlanner(),
                new PlanValidator(registry),
                new ExplanationWriter(),
                properties);
    }
}
