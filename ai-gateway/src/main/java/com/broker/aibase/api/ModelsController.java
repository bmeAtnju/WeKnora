package com.broker.aibase.api;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.broker.aibase.config.AiBaseProperties;

@RestController
public class ModelsController {

    private final AiBaseProperties properties;

    public ModelsController(AiBaseProperties properties) {
        this.properties = properties;
    }

    @GetMapping("/v1/models")
    public Map<String, Object> list() {
        return Map.of(
                "object", "list",
                "data", List.of(Map.of(
                        "id", properties.getModelName(),
                        "object", "model",
                        "owned_by", "broker-ai-base")));
    }
}
