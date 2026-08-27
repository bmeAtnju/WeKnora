package com.broker.aibase.ontology;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum Scenario {
    RELEASE("release"),
    TROUBLESHOOT("troubleshoot"),
    CONFIG_CHANGE("config_change");

    private final String id;

    Scenario(String id) {
        this.id = id;
    }

    @JsonValue
    public String id() {
        return id;
    }

    @JsonCreator
    public static Scenario fromId(String raw) {
        if (raw == null) {
            return null;
        }
        String id = raw.trim().toLowerCase().replace('-', '_');
        for (Scenario scenario : values()) {
            if (scenario.id.equals(id)) {
                return scenario;
            }
        }
        return switch (id) {
            case "publish", "deploy", "rollout" -> RELEASE;
            case "incident", "debug", "fault" -> TROUBLESHOOT;
            case "config", "configuration", "change" -> CONFIG_CHANGE;
            default -> null;
        };
    }
}
