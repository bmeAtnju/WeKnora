package com.broker.aibase.weknora;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.broker.aibase.config.AiBaseProperties;
import com.broker.aibase.evidence.EvidenceChunk;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@Component
public class WeKnoraClient {

    private static final Logger log = LoggerFactory.getLogger(WeKnoraClient.class);
    private final AiBaseProperties properties;
    private final RestClient restClient;

    @Autowired
    public WeKnoraClient(AiBaseProperties properties) {
        this.properties = properties;
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        int timeout = (int) Math.max(1000, properties.getWeknora().getTimeoutMs());
        factory.setConnectTimeout(Duration.ofMillis(timeout));
        factory.setReadTimeout(Duration.ofMillis(timeout));
        RestClient.Builder builder = RestClient.builder()
                .baseUrl(trimSlash(properties.getWeknora().getBaseUrl()))
                .requestFactory(factory);
        if (properties.getWeknora().getApiKey() != null && !properties.getWeknora().getApiKey().isBlank()) {
            builder.defaultHeader("X-API-Key", properties.getWeknora().getApiKey());
        }
        if (properties.getWeknora().getTenantId() != null && !properties.getWeknora().getTenantId().isBlank()) {
            builder.defaultHeader("X-Tenant-ID", properties.getWeknora().getTenantId());
        }
        this.restClient = builder.build();
    }

    WeKnoraClient(AiBaseProperties properties, RestClient restClient) {
        this.properties = properties;
        this.restClient = restClient;
    }

    public List<EvidenceChunk> retrieve(String knowledgeBaseId, RetrieveQuery query) {
        Envelope envelope = restClient.post()
                .uri("/api/v1/knowledge-bases/{id}/ai-base/retrieve", knowledgeBaseId)
                .contentType(MediaType.APPLICATION_JSON)
                .body(query)
                .retrieve()
                .body(Envelope.class);
        if (envelope == null || envelope.data == null) {
            log.warn("WeKnora retrieve returned empty payload for kb={}", knowledgeBaseId);
            return List.of();
        }
        return envelope.data;
    }

    public List<EvidenceChunk> retrieveAll(RetrieveQuery query) {
        List<String> ids = properties.getWeknora().getKnowledgeBaseIds();
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        List<EvidenceChunk> all = new ArrayList<>();
        for (String id : ids) {
            if (id == null || id.isBlank()) {
                continue;
            }
            all.addAll(retrieve(id.trim(), query));
        }
        return all;
    }

    private static String trimSlash(String baseUrl) {
        if (baseUrl == null || baseUrl.isBlank()) {
            return "http://localhost:8080";
        }
        return baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }

    public record RetrieveQuery(
            String query,
            @JsonProperty("scenario_tags") List<String> scenarioTags,
            @JsonProperty("process_step_tags") List<String> processStepTags,
            @JsonProperty("node_tags") List<String> nodeTags,
            @JsonProperty("api_tags") List<String> apiTags,
            @JsonProperty("match_count") int matchCount) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    static class Envelope {
        public boolean success;
        public List<EvidenceChunk> data;
    }
}
