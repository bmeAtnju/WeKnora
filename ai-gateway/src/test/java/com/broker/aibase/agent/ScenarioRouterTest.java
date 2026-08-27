package com.broker.aibase.agent;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.broker.aibase.ontology.Scenario;

class ScenarioRouterTest {

    private final ScenarioRouter router = new ScenarioRouter();

    @Test
    void detectsReleaseFromChineseKeywords() {
        ScenarioDecision decision = router.route("生产环境灰度发布 1.2.3", "", null, null);
        assertThat(decision.scenario()).isEqualTo(Scenario.RELEASE);
        assertThat(decision.environment()).isEqualTo("prod");
        assertThat(decision.goal()).contains("1.2.3");
    }

    @Test
    void detectsTroubleshootFromIncidentLanguage() {
        ScenarioDecision decision = router.route("撮合超时告警，帮我排障", "", null, null);
        assertThat(decision.scenario()).isEqualTo(Scenario.TROUBLESHOOT);
    }

    @Test
    void detectsConfigChange() {
        ScenarioDecision decision = router.route("准备做一次配置变更，打开新开关", "", null, null);
        assertThat(decision.scenario()).isEqualTo(Scenario.CONFIG_CHANGE);
    }

    @Test
    void explicitScenarioWins() {
        ScenarioDecision decision = router.route("随便说点什么", "", "release", "test");
        assertThat(decision.scenario()).isEqualTo(Scenario.RELEASE);
        assertThat(decision.explicit()).isTrue();
        assertThat(decision.environment()).isEqualTo("test");
    }
}
