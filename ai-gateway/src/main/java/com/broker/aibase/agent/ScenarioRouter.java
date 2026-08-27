package com.broker.aibase.agent;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Component;

import com.broker.aibase.ontology.Scenario;

@Component
public class ScenarioRouter {

    private static final Pattern LABELED_VERSION =
            Pattern.compile("(?:版本|version)\\s*[:=]?\\s*([vV]?\\d+[\\w.-]*)", Pattern.CASE_INSENSITIVE);
    private static final Pattern DOTTED_VERSION = Pattern.compile("\\b([vV]?\\d+\\.\\d+[\\w.-]*)");

    public ScenarioDecision route(String query, String conversation, String explicitScenario, String explicitEnv) {
        String blob = (nullToEmpty(conversation) + "\n" + nullToEmpty(query)).toLowerCase(Locale.ROOT);
        Scenario scenario = Scenario.fromId(explicitScenario);
        boolean explicit = scenario != null;
        if (scenario == null) {
            scenario = score(blob);
        }
        String env = firstNonBlank(explicitEnv, detectEnvironment(blob), "unspecified");
        String goal = detectGoal(scenario, query);
        double confidence = explicit ? 1.0 : 0.7;
        return new ScenarioDecision(scenario, env, goal, confidence, explicit);
    }

    Scenario score(String blob) {
        int release = count(blob, "发布", "上线", "回滚", "灰度", "release", "deploy", "rollout", "canary");
        int troubleshoot = count(blob, "排障", "故障", "告警", "超时", "报错", "异常", "incident", "troubleshoot", "health");
        int config = count(blob, "配置变更", "参数变更", "feature flag", "开关", "config_change", "配置项");
        if (config >= release && config >= troubleshoot && config > 0) {
            return Scenario.CONFIG_CHANGE;
        }
        if (release >= troubleshoot && release > 0) {
            return Scenario.RELEASE;
        }
        if (troubleshoot > 0) {
            return Scenario.TROUBLESHOOT;
        }
        return Scenario.TROUBLESHOOT;
    }

    private static String detectEnvironment(String blob) {
        if (containsAny(blob, "生产", "prod", "production")) {
            return "prod";
        }
        if (containsAny(blob, "预发", "staging", "uat")) {
            return "staging";
        }
        if (containsAny(blob, "测试", "test", "qa")) {
            return "test";
        }
        return "";
    }

    private static String detectGoal(Scenario scenario, String query) {
        String trimmed = nullToEmpty(query).trim();
        Matcher matcher = LABELED_VERSION.matcher(nullToEmpty(query));
        String version = "";
        if (matcher.find()) {
            version = matcher.group(1);
        } else {
            Matcher dotted = DOTTED_VERSION.matcher(nullToEmpty(query));
            if (dotted.find()) {
                version = dotted.group(1);
            }
        }
        return switch (scenario) {
            case RELEASE -> version.isEmpty() ? "发布/回滚编排" : "发布版本 " + version;
            case TROUBLESHOOT -> trimmed.isEmpty() ? "排障定位" : "排障：" + abbreviate(trimmed);
            case CONFIG_CHANGE -> "配置变更";
        };
    }

    private static int count(String blob, String... needles) {
        int total = 0;
        for (String needle : needles) {
            if (blob.contains(needle.toLowerCase(Locale.ROOT))) {
                total++;
            }
        }
        return total;
    }

    private static boolean containsAny(String blob, String... needles) {
        return count(blob, needles) > 0;
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value.trim();
            }
        }
        return "";
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private static String abbreviate(String value) {
        return value.length() <= 48 ? value : value.substring(0, 48) + "…";
    }
}
