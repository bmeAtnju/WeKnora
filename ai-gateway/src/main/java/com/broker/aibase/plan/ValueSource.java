package com.broker.aibase.plan;

public final class ValueSource {
    public static final String USER = "user";
    public static final String USER_OR_CONTEXT = "user_or_context";
    public static final String EVIDENCE = "evidence";
    public static final String NODE_CONTRACT = "node_contract";
    public static final String PLAN_DEFAULTS = "plan_defaults";
    public static final String ARTIFACT_OR_EVIDENCE = "artifact_or_evidence";

    private ValueSource() {
    }

    public static boolean known(String value) {
        return USER.equals(value)
                || USER_OR_CONTEXT.equals(value)
                || EVIDENCE.equals(value)
                || NODE_CONTRACT.equals(value)
                || PLAN_DEFAULTS.equals(value)
                || ARTIFACT_OR_EVIDENCE.equals(value);
    }
}
