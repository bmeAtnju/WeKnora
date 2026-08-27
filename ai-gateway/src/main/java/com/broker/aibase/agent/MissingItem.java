package com.broker.aibase.agent;

public record MissingItem(String type, String key, String reason) {

    public String asText() {
        return type + ":" + key + " (" + reason + ")";
    }
}
