package com.broker.aibase.ontology;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ProcessOntology {

    private String displayName = "";
    private List<String> constraints = new ArrayList<>();
    private List<StepDefinition> steps = new ArrayList<>();

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public List<String> getConstraints() {
        return constraints;
    }

    public void setConstraints(List<String> constraints) {
        this.constraints = constraints == null ? new ArrayList<>() : constraints;
    }

    public List<StepDefinition> getSteps() {
        return steps;
    }

    public void setSteps(List<StepDefinition> steps) {
        this.steps = steps == null ? new ArrayList<>() : steps;
    }

    public List<StepDefinition> requiredSteps() {
        return steps.stream().filter(StepDefinition::isRequired).toList();
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class StepDefinition {
        private String stepId;
        private String catalogId;
        private String goal;
        private boolean required = true;
        private List<FieldRef> preconditions = new ArrayList<>();
        private ActionDef action = new ActionDef();
        private List<EndpointRef> endpoints = new ArrayList<>();
        private List<CheckRef> validation = new ArrayList<>();
        private FailureDef failurePolicy = new FailureDef();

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

        public boolean isRequired() {
            return required;
        }

        public void setRequired(boolean required) {
            this.required = required;
        }

        public List<FieldRef> getPreconditions() {
            return preconditions;
        }

        public void setPreconditions(List<FieldRef> preconditions) {
            this.preconditions = preconditions == null ? new ArrayList<>() : preconditions;
        }

        public ActionDef getAction() {
            return action;
        }

        public void setAction(ActionDef action) {
            this.action = action == null ? new ActionDef() : action;
        }

        public List<EndpointRef> getEndpoints() {
            return endpoints;
        }

        public void setEndpoints(List<EndpointRef> endpoints) {
            this.endpoints = endpoints == null ? new ArrayList<>() : endpoints;
        }

        public List<CheckRef> getValidation() {
            return validation;
        }

        public void setValidation(List<CheckRef> validation) {
            this.validation = validation == null ? new ArrayList<>() : validation;
        }

        public FailureDef getFailurePolicy() {
            return failurePolicy;
        }

        public void setFailurePolicy(FailureDef failurePolicy) {
            this.failurePolicy = failurePolicy == null ? new FailureDef() : failurePolicy;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class FieldRef {
        private String field;
        private boolean required = true;

        public String getField() {
            return field;
        }

        public void setField(String field) {
            this.field = field;
        }

        public boolean isRequired() {
            return required;
        }

        public void setRequired(boolean required) {
            this.required = required;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ActionDef {
        private String type = "instruction";
        private String details = "";
        private List<String> nodes = new ArrayList<>();

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getDetails() {
            return details;
        }

        public void setDetails(String details) {
            this.details = details;
        }

        public List<String> getNodes() {
            return nodes;
        }

        public void setNodes(List<String> nodes) {
            this.nodes = nodes == null ? new ArrayList<>() : nodes;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class EndpointRef {
        private String nodeId;
        private String endpointAlias;

        public String getNodeId() {
            return nodeId;
        }

        public void setNodeId(String nodeId) {
            this.nodeId = nodeId;
        }

        public String getEndpointAlias() {
            return endpointAlias;
        }

        public void setEndpointAlias(String endpointAlias) {
            this.endpointAlias = endpointAlias;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class CheckRef {
        private String checkField;
        private String expected;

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
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class FailureDef {
        private String onFailure = "STOP_AND_REQUEST_APPROVAL";
        private List<String> rollbackSteps = new ArrayList<>();

        public String getOnFailure() {
            return onFailure;
        }

        public void setOnFailure(String onFailure) {
            this.onFailure = onFailure;
        }

        public List<String> getRollbackSteps() {
            return rollbackSteps;
        }

        public void setRollbackSteps(List<String> rollbackSteps) {
            this.rollbackSteps = rollbackSteps == null ? new ArrayList<>() : rollbackSteps;
        }
    }
}
