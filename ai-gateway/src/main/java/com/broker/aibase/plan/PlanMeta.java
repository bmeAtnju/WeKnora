package com.broker.aibase.plan;

import java.util.ArrayList;
import java.util.List;

import com.broker.aibase.ontology.Scenario;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class PlanMeta {

    private String version = "1.0";
    private Scenario scenario;
    private String environment;
    private String goal;
    private int roundsUsed;
    private String stopReason;
    private long timeBudgetMs;
    private double evidenceCoverage;
    private List<String> missingItems = new ArrayList<>();

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public Scenario getScenario() {
        return scenario;
    }

    public void setScenario(Scenario scenario) {
        this.scenario = scenario;
    }

    public String getEnvironment() {
        return environment;
    }

    public void setEnvironment(String environment) {
        this.environment = environment;
    }

    public String getGoal() {
        return goal;
    }

    public void setGoal(String goal) {
        this.goal = goal;
    }

    public int getRoundsUsed() {
        return roundsUsed;
    }

    public void setRoundsUsed(int roundsUsed) {
        this.roundsUsed = roundsUsed;
    }

    public String getStopReason() {
        return stopReason;
    }

    public void setStopReason(String stopReason) {
        this.stopReason = stopReason;
    }

    public long getTimeBudgetMs() {
        return timeBudgetMs;
    }

    public void setTimeBudgetMs(long timeBudgetMs) {
        this.timeBudgetMs = timeBudgetMs;
    }

    public double getEvidenceCoverage() {
        return evidenceCoverage;
    }

    public void setEvidenceCoverage(double evidenceCoverage) {
        this.evidenceCoverage = evidenceCoverage;
    }

    public List<String> getMissingItems() {
        return missingItems;
    }

    public void setMissingItems(List<String> missingItems) {
        this.missingItems = missingItems == null ? new ArrayList<>() : missingItems;
    }
}
