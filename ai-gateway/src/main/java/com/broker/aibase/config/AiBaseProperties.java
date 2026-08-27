package com.broker.aibase.config;

import java.util.ArrayList;
import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "ai-base")
public class AiBaseProperties {

    private String modelName = "broker-ai-base";
    private List<String> apiKeys = new ArrayList<>();
    private int maxRounds = 2;
    private long timeBudgetMs = 5000;
    private double coverageThreshold = 0.8;
    private int rateLimitPerMinute = 60;
    private WeKnora weknora = new WeKnora();

    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }

    public List<String> getApiKeys() {
        return apiKeys;
    }

    public void setApiKeys(List<String> apiKeys) {
        this.apiKeys = apiKeys;
    }

    public int getMaxRounds() {
        return maxRounds;
    }

    public void setMaxRounds(int maxRounds) {
        this.maxRounds = maxRounds;
    }

    public long getTimeBudgetMs() {
        return timeBudgetMs;
    }

    public void setTimeBudgetMs(long timeBudgetMs) {
        this.timeBudgetMs = timeBudgetMs;
    }

    public double getCoverageThreshold() {
        return coverageThreshold;
    }

    public void setCoverageThreshold(double coverageThreshold) {
        this.coverageThreshold = coverageThreshold;
    }

    public int getRateLimitPerMinute() {
        return rateLimitPerMinute;
    }

    public void setRateLimitPerMinute(int rateLimitPerMinute) {
        this.rateLimitPerMinute = rateLimitPerMinute;
    }

    public WeKnora getWeknora() {
        return weknora;
    }

    public void setWeknora(WeKnora weknora) {
        this.weknora = weknora;
    }

    public static class WeKnora {
        private boolean enabled;
        private String baseUrl = "http://localhost:8080";
        private String apiKey = "";
        private String tenantId = "";
        private List<String> knowledgeBaseIds = new ArrayList<>();
        private long timeoutMs = 8000;
        private boolean fallbackToFiles = true;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public String getBaseUrl() {
            return baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }

        public String getApiKey() {
            return apiKey;
        }

        public void setApiKey(String apiKey) {
            this.apiKey = apiKey;
        }

        public String getTenantId() {
            return tenantId;
        }

        public void setTenantId(String tenantId) {
            this.tenantId = tenantId;
        }

        public List<String> getKnowledgeBaseIds() {
            return knowledgeBaseIds;
        }

        public void setKnowledgeBaseIds(List<String> knowledgeBaseIds) {
            this.knowledgeBaseIds = knowledgeBaseIds;
        }

        public long getTimeoutMs() {
            return timeoutMs;
        }

        public void setTimeoutMs(long timeoutMs) {
            this.timeoutMs = timeoutMs;
        }

        public boolean isFallbackToFiles() {
            return fallbackToFiles;
        }

        public void setFallbackToFiles(boolean fallbackToFiles) {
            this.fallbackToFiles = fallbackToFiles;
        }
    }
}
