package com.broker.aibase.plan;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class PlanJson {

    private List<Step> steps = new ArrayList<>();
    private List<Node> nodes = new ArrayList<>();
    private List<String> constraints = new ArrayList<>();
    private List<String> requiredMissingInfo = new ArrayList<>();

    public List<Step> getSteps() {
        return steps;
    }

    public void setSteps(List<Step> steps) {
        this.steps = steps == null ? new ArrayList<>() : steps;
    }

    public List<Node> getNodes() {
        return nodes;
    }

    public void setNodes(List<Node> nodes) {
        this.nodes = nodes == null ? new ArrayList<>() : nodes;
    }

    public List<String> getConstraints() {
        return constraints;
    }

    public void setConstraints(List<String> constraints) {
        this.constraints = constraints == null ? new ArrayList<>() : constraints;
    }

    public List<String> getRequiredMissingInfo() {
        return requiredMissingInfo;
    }

    public void setRequiredMissingInfo(List<String> requiredMissingInfo) {
        this.requiredMissingInfo = requiredMissingInfo == null ? new ArrayList<>() : requiredMissingInfo;
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Step {
        private String stepId;
        private String catalogId;
        private String goal;
        private List<FieldSource> preconditions = new ArrayList<>();
        private Action action = new Action();
        private List<ApiCall> apiCalls = new ArrayList<>();
        private Validation validation;
        private FailurePolicy failurePolicy;

        public String getStepId() {
            return stepId;
        }

        public void setStepId(String stepId) {
            this.stepId = stepId;
        }

        public String getCatalogId() {
            return catalogId;
        }

        public void setCatalogId(String catalogId) {
            this.catalogId = catalogId;
        }

        public String getGoal() {
            return goal;
        }

        public void setGoal(String goal) {
            this.goal = goal;
        }

        public List<FieldSource> getPreconditions() {
            return preconditions;
        }

        public void setPreconditions(List<FieldSource> preconditions) {
            this.preconditions = preconditions == null ? new ArrayList<>() : preconditions;
        }

        public Action getAction() {
            return action;
        }

        public void setAction(Action action) {
            this.action = action == null ? new Action() : action;
        }

        public List<ApiCall> getApiCalls() {
            return apiCalls;
        }

        public void setApiCalls(List<ApiCall> apiCalls) {
            this.apiCalls = apiCalls == null ? new ArrayList<>() : apiCalls;
        }

        public Validation getValidation() {
            return validation;
        }

        public void setValidation(Validation validation) {
            this.validation = validation;
        }

        public FailurePolicy getFailurePolicy() {
            return failurePolicy;
        }

        public void setFailurePolicy(FailurePolicy failurePolicy) {
            this.failurePolicy = failurePolicy;
        }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class FieldSource {
        private String field;
        private String source;

        public FieldSource() {
        }

        public FieldSource(String field, String source) {
            this.field = field;
            this.source = source;
        }

        public String getField() {
            return field;
        }

        public void setField(String field) {
            this.field = field;
        }

        public String getSource() {
            return source;
        }

        public void setSource(String source) {
            this.source = source;
        }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Action {
        private String type = "instruction";
        private List<String> nodes;
        private List<Detail> details;

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public List<String> getNodes() {
            return nodes;
        }

        public void setNodes(List<String> nodes) {
            this.nodes = nodes;
        }

        public List<Detail> getDetails() {
            return details;
        }

        public void setDetails(List<Detail> details) {
            this.details = details;
        }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Detail {
        private String text;
        private String source;

        public Detail() {
        }

        public Detail(String text, String source) {
            this.text = text;
            this.source = source;
        }

        public String getText() {
            return text;
        }

        public void setText(String text) {
            this.text = text;
        }

        public String getSource() {
            return source;
        }

        public void setSource(String source) {
            this.source = source;
        }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class ApiCall {
        private String nodeId;
        private String protocol;
        private String endpointAlias;
        private Map<String, ParamBinding> params = new LinkedHashMap<>();
        private ParamBinding timeoutsMs;
        private RetryBinding retries;
        private ParamBinding idempotencyKey;

        public String getNodeId() {
            return nodeId;
        }

        public void setNodeId(String nodeId) {
            this.nodeId = nodeId;
        }

        public String getProtocol() {
            return protocol;
        }

        public void setProtocol(String protocol) {
            this.protocol = protocol;
        }

        public String getEndpointAlias() {
            return endpointAlias;
        }

        public void setEndpointAlias(String endpointAlias) {
            this.endpointAlias = endpointAlias;
        }

        public Map<String, ParamBinding> getParams() {
            return params;
        }

        public void setParams(Map<String, ParamBinding> params) {
            this.params = params == null ? new LinkedHashMap<>() : params;
        }

        public ParamBinding getTimeoutsMs() {
            return timeoutsMs;
        }

        public void setTimeoutsMs(ParamBinding timeoutsMs) {
            this.timeoutsMs = timeoutsMs;
        }

        public RetryBinding getRetries() {
            return retries;
        }

        public void setRetries(RetryBinding retries) {
            this.retries = retries;
        }

        public ParamBinding getIdempotencyKey() {
            return idempotencyKey;
        }

        public void setIdempotencyKey(ParamBinding idempotencyKey) {
            this.idempotencyKey = idempotencyKey;
        }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class ParamBinding {
        private String valueSource;
        private String fieldKey;

        public ParamBinding() {
        }

        public ParamBinding(String valueSource, String fieldKey) {
            this.valueSource = valueSource;
            this.fieldKey = fieldKey;
        }

        public String getValueSource() {
            return valueSource;
        }

        public void setValueSource(String valueSource) {
            this.valueSource = valueSource;
        }

        public String getFieldKey() {
            return fieldKey;
        }

        public void setFieldKey(String fieldKey) {
            this.fieldKey = fieldKey;
        }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class RetryBinding {
        private ParamBinding max;
        private ParamBinding backoffMs;

        public ParamBinding getMax() {
            return max;
        }

        public void setMax(ParamBinding max) {
            this.max = max;
        }

        public ParamBinding getBackoffMs() {
            return backoffMs;
        }

        public void setBackoffMs(ParamBinding backoffMs) {
            this.backoffMs = backoffMs;
        }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Validation {
        private List<Check> checks = new ArrayList<>();

        public List<Check> getChecks() {
            return checks;
        }

        public void setChecks(List<Check> checks) {
            this.checks = checks == null ? new ArrayList<>() : checks;
        }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Check {
        private String checkField;
        private String expected;
        private String source;

        public Check() {
        }

        public Check(String checkField, String expected, String source) {
            this.checkField = checkField;
            this.expected = expected;
            this.source = source;
        }

        public String getCheckField() {
            return checkField;
        }

        public void setCheckField(String checkField) {
            this.checkField = checkField;
        }

        public String getExpected() {
            return expected;
        }

        public void setExpected(String expected) {
            this.expected = expected;
        }

        public String getSource() {
            return source;
        }

        public void setSource(String source) {
            this.source = source;
        }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class FailurePolicy {
        private String onFailure;
        private Rollback rollback;
        private String source;

        public String getOnFailure() {
            return onFailure;
        }

        public void setOnFailure(String onFailure) {
            this.onFailure = onFailure;
        }

        public Rollback getRollback() {
            return rollback;
        }

        public void setRollback(Rollback rollback) {
            this.rollback = rollback;
        }

        public String getSource() {
            return source;
        }

        public void setSource(String source) {
            this.source = source;
        }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Rollback {
        private List<String> suggestedSteps = new ArrayList<>();

        public List<String> getSuggestedSteps() {
            return suggestedSteps;
        }

        public void setSuggestedSteps(List<String> suggestedSteps) {
            this.suggestedSteps = suggestedSteps == null ? new ArrayList<>() : suggestedSteps;
        }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Node {
        private String nodeId;
        private String displayName;
        private String ip;
        private String protocol;
        private String source = "node_contract_registry";

        public String getNodeId() {
            return nodeId;
        }

        public void setNodeId(String nodeId) {
            this.nodeId = nodeId;
        }

        public String getDisplayName() {
            return displayName;
        }

        public void setDisplayName(String displayName) {
            this.displayName = displayName;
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

        public String getSource() {
            return source;
        }

        public void setSource(String source) {
            this.source = source;
        }
    }
}
