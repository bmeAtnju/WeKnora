package com.broker.aibase.weknora;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;

import com.broker.aibase.agent.EvidenceRetriever;
import com.broker.aibase.agent.MissingItem;
import com.broker.aibase.agent.ScenarioDecision;
import com.broker.aibase.evidence.EvidenceChunk;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;

@Component
public class FileEvidenceRetriever implements EvidenceRetriever {

    private static final Logger log = LoggerFactory.getLogger(FileEvidenceRetriever.class);
    private final List<EvidenceChunk> corpus;

    @Autowired
    public FileEvidenceRetriever() {
        this.corpus = loadCorpus();
    }

    FileEvidenceRetriever(List<EvidenceChunk> corpus) {
        this.corpus = corpus;
    }

    @Override
    public List<EvidenceChunk> retrieve(String query, ScenarioDecision decision, List<MissingItem> missingItems) {
        List<Scored> scored = new ArrayList<>();
        for (EvidenceChunk chunk : corpus) {
            double score = score(chunk, query, decision, missingItems);
            if (score > 0) {
                EvidenceChunk copy = copy(chunk);
                copy.setScore(score);
                scored.add(new Scored(copy, score));
            }
        }
        scored.sort(Comparator.comparingDouble(Scored::score).reversed());
        List<EvidenceChunk> top = scored.stream().limit(8).map(Scored::chunk).toList();
        if (!top.isEmpty()) {
            return top;
        }
        return corpus.stream()
                .filter(chunk -> chunk.getScenarioTags().stream()
                        .anyMatch(tag -> tag.equalsIgnoreCase(decision.scenario().id())))
                .limit(8)
                .toList();
    }

    private static double score(
            EvidenceChunk chunk, String query, ScenarioDecision decision, List<MissingItem> missingItems) {
        String blob = chunk.blob();
        double score = 0;
        for (String token : tokens(query)) {
            if (blob.contains(token)) {
                score += 1.0;
            }
        }
        if (chunk.getScenarioTags().stream().anyMatch(tag -> tag.equalsIgnoreCase(decision.scenario().id()))) {
            score += 2.0;
        }
        if (missingItems != null) {
            for (MissingItem missing : missingItems) {
                String key = missing.key() == null ? "" : missing.key().toLowerCase(Locale.ROOT);
                if (!key.isBlank() && blob.contains(key)) {
                    score += 1.5;
                }
            }
        }
        return score;
    }

    private static List<String> tokens(String query) {
        if (query == null || query.isBlank()) {
            return List.of();
        }
        return Arrays.stream(query.toLowerCase(Locale.ROOT).split("[\\s,;:：、|]+"))
                .map(String::trim)
                .filter(token -> token.length() >= 2)
                .toList();
    }

    private static List<EvidenceChunk> loadCorpus() {
        List<EvidenceChunk> chunks = new ArrayList<>();
        try {
            Resource[] resources = new PathMatchingResourcePatternResolver()
                    .getResources("classpath*:knowledge/runbooks/*.md");
            ObjectMapper yaml = new ObjectMapper(new YAMLFactory());
            for (Resource resource : resources) {
                chunks.add(parse(resource, yaml));
            }
        } catch (IOException ex) {
            log.warn("Failed to load bundled runbooks: {}", ex.getMessage());
        }
        return chunks;
    }

    private static EvidenceChunk parse(Resource resource, ObjectMapper yaml) throws IOException {
        String raw;
        try (InputStream in = resource.getInputStream()) {
            raw = new String(in.readAllBytes());
        }
        Meta meta = new Meta();
        String body = raw;
        if (raw.startsWith("---")) {
            int end = raw.indexOf("\n---", 3);
            if (end > 0) {
                String front = raw.substring(3, end).trim();
                meta = yaml.readValue(front, Meta.class);
                body = raw.substring(end + 4).trim();
            }
        }
        EvidenceChunk chunk = new EvidenceChunk();
        String filename = resource.getFilename() == null ? "runbook.md" : resource.getFilename();
        chunk.setEvidenceId("file#" + filename);
        chunk.setSourceType(meta.sourceType == null ? "runbook" : meta.sourceType);
        chunk.setScenarioTags(orEmpty(meta.scenarioTags));
        chunk.setProcessStepTags(orEmpty(meta.processStepTags));
        chunk.setNodeTags(orEmpty(meta.nodeTags));
        chunk.setApiTags(orEmpty(meta.apiTags));
        chunk.setTitle(filename.replace(".md", ""));
        chunk.setContent(body);
        chunk.getLocator().setFilePath("knowledge/runbooks/" + filename);
        chunk.setMetadata(Map.of("source", "bundled-runbook"));
        return chunk;
    }

    private static List<String> orEmpty(List<String> values) {
        return values == null ? new ArrayList<>() : new ArrayList<>(values);
    }

    private static EvidenceChunk copy(EvidenceChunk src) {
        EvidenceChunk copy = new EvidenceChunk();
        copy.setEvidenceId(src.getEvidenceId());
        copy.setSourceType(src.getSourceType());
        copy.setScenarioTags(new ArrayList<>(src.getScenarioTags()));
        copy.setProcessStepTags(new ArrayList<>(src.getProcessStepTags()));
        copy.setNodeTags(new ArrayList<>(src.getNodeTags()));
        copy.setApiTags(new ArrayList<>(src.getApiTags()));
        copy.setLocator(src.getLocator());
        copy.setContent(src.getContent());
        copy.setTitle(src.getTitle());
        copy.setMetadata(src.getMetadata());
        return copy;
    }

    private record Scored(EvidenceChunk chunk, double score) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    static class Meta {
        public String sourceType;
        public List<String> scenarioTags;
        public List<String> processStepTags;
        public List<String> nodeTags;
        public List<String> apiTags;
    }
}
