package com.broker.aibase.registry;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class NodeContract {

    private String nodeId;
    private String nodeName;
    private String ip;
    private String protocol;
    private Integer timeoutsMs;
    private RetryPolicy retries = new RetryPolicy();
    private List<Endpoint> endpoints = new ArrayList<>();

    public String getNodeId() {
        return nodeId;
    }

    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }

    public String getNodeName() {
        return nodeName;
    }

    public void setNodeName(String nodeName) {
        this.nodeName = nodeName;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public String getProtocol() {
        return protocol;
    }

    public void setProtocol(String protocol) {
        this.protocol = protocol;
    }

    public Integer getTimeoutsMs() {
        return timeoutsMs;
    }

    public void setTimeoutsMs(Integer timeoutsMs) {
        this.timeoutsMs = timeoutsMs;
    }

    public RetryPolicy getRetries() {
        return retries;
    }

    public void setRetries(RetryPolicy retries) {
        this.retries = retries == null ? new RetryPolicy() : retries;
    }

    public List<Endpoint> getEndpoints() {
        return endpoints;
    }

    public void setEndpoints(List<Endpoint> endpoints) {
        this.endpoints = endpoints == null ? new ArrayList<>() : endpoints;
    }

    public Endpoint endpoint(String alias) {
        if (alias == null) {
            return null;
        }
        return endpoints.stream()
                .filter(item -> alias.equals(item.getAlias()))
                .findFirst()
                .orElse(null);
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class RetryPolicy {
        private int max = 0;
        private int backoffMs = 0;

        public int getMax() {
            return max;
        }

        public void setMax(int max) {
            this.max = max;
        }

        public int getBackoffMs() {
            return backoffMs;
        }

        public void setBackoffMs(int backoffMs) {
            this.backoffMs = backoffMs;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Endpoint {
        private String alias;
        private List<Param> params = new ArrayList<>();
        private String idempotencyFieldKey;
        private String idempotencySource;

        public String getAlias() {
            return alias;
        }

        public void setAlias(String alias) {
            this.alias = alias;
        }

        public List<Param> getParams() {
            return params;
        }

        public void setParams(List<Param> params) {
            this.params = params == null ? new ArrayList<>() : params;
        }

        public String getIdempotencyFieldKey() {
            return idempotencyFieldKey;
        }

        public void setIdempotencyFieldKey(String idempotencyFieldKey) {
            this.idempotencyFieldKey = idempotencyFieldKey;
        }

        public String getIdempotencySource() {
            return idempotencySource;
        }

        public void setIdempotencySource(String idempotencySource) {
            this.idempotencySource = idempotencySource;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Param {
        private String name;
        private String type = "string";
        private String preferredSource = "user_or_context";
        private String fieldKey;
        private boolean required = true;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getPreferredSource() {
            return preferredSource;
        }

        public void setPreferredSource(String preferredSource) {
            this.preferredSource = preferredSource;
        }

        public String getFieldKey() {
            return fieldKey;
        }

        public void setFieldKey(String fieldKey) {
            this.fieldKey = fieldKey;
        }

        public boolean isRequired() {
            return required;
        }

        public void setRequired(boolean required) {
            this.required = required;
        }
    }
}
