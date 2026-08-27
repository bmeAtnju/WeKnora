package com.broker.aibase.evidence;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class EvidenceChunk {

    private String evidenceId;
    private String sourceType;
    private List<String> scenarioTags = new ArrayList<>();
    private List<String> processStepTags = new ArrayList<>();
    private List<String> nodeTags = new ArrayList<>();
    private List<String> apiTags = new ArrayList<>();
    private Locator locator = new Locator();
    private String content = "";
    private double score;
    private String title = "";
    private Map<String, String> metadata = new LinkedHashMap<>();

    public String getEvidenceId() {
        return evidenceId;
    }

    public void setEvidenceId(String evidenceId) {
        this.evidenceId = evidenceId;
    }

    public String getSourceType() {
        return sourceType;
    }

    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }

    public List<String> getScenarioTags() {
        return scenarioTags;
    }

    public void setScenarioTags(List<String> scenarioTags) {
        this.scenarioTags = scenarioTags == null ? new ArrayList<>() : scenarioTags;
    }

    public List<String> getProcessStepTags() {
        return processStepTags;
    }

    public void setProcessStepTags(List<String> processStepTags) {
        this.processStepTags = processStepTags == null ? new ArrayList<>() : processStepTags;
    }

    public List<String> getNodeTags() {
        return nodeTags;
    }

    public void setNodeTags(List<String> nodeTags) {
        this.nodeTags = nodeTags == null ? new ArrayList<>() : nodeTags;
    }

    public List<String> getApiTags() {
        return apiTags;
    }

    public void setApiTags(List<String> apiTags) {
        this.apiTags = apiTags == null ? new ArrayList<>() : apiTags;
    }

    public Locator getLocator() {
        return locator;
    }

    public void setLocator(Locator locator) {
        this.locator = locator == null ? new Locator() : locator;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content == null ? "" : content;
    }

    public double getScore() {
        return score;
    }

    public void setScore(double score) {
        this.score = score;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title == null ? "" : title;
    }

    public Map<String, String> getMetadata() {
        return metadata;
    }

    public void setMetadata(Map<String, String> metadata) {
        this.metadata = metadata == null ? new LinkedHashMap<>() : metadata;
    }

    public String blob() {
        return (title + " " + content + " " + String.join(" ", processStepTags) + " " + String.join(" ", nodeTags)
                + " " + String.join(" ", apiTags)).toLowerCase();
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Locator {
        private String filePath = "";
        private int startAt;
        private int endAt;
        private int chunkIndex;

        public String getFilePath() {
            return filePath;
        }

        public void setFilePath(String filePath) {
            this.filePath = filePath;
        }

        public int getStartAt() {
            return startAt;
        }

        public void setStartAt(int startAt) {
            this.startAt = startAt;
        }

        public int getEndAt() {
            return endAt;
        }

        public void setEndAt(int endAt) {
            this.endAt = endAt;
        }

        public int getChunkIndex() {
            return chunkIndex;
        }

        public void setChunkIndex(int chunkIndex) {
            this.chunkIndex = chunkIndex;
        }
    }
}
