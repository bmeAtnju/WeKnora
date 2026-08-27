package com.broker.aibase.weknora;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import com.broker.aibase.agent.EvidenceRetriever;
import com.broker.aibase.agent.MissingItem;
import com.broker.aibase.agent.ScenarioDecision;
import com.broker.aibase.config.AiBaseProperties;
import com.broker.aibase.evidence.EvidenceChunk;

@Component
@Primary
public class CompositeEvidenceRetriever implements EvidenceRetriever {

    private static final Logger log = LoggerFactory.getLogger(CompositeEvidenceRetriever.class);

    private final WeKnoraClient weKnoraClient;
    private final FileEvidenceRetriever fileEvidenceRetriever;
    private final AiBaseProperties properties;

    public CompositeEvidenceRetriever(
            WeKnoraClient weKnoraClient,
            FileEvidenceRetriever fileEvidenceRetriever,
            AiBaseProperties properties) {
        this.weKnoraClient = weKnoraClient;
        this.fileEvidenceRetriever = fileEvidenceRetriever;
        this.properties = properties;
    }

    @Override
    public List<EvidenceChunk> retrieve(String query, ScenarioDecision decision, List<MissingItem> missingItems) {
        if (properties.getWeknora().isEnabled()) {
            try {
                List<String> processTags = new ArrayList<>();
                List<String> nodeTags = new ArrayList<>();
                if (missingItems != null) {
                    for (MissingItem missing : missingItems) {
                        if ("precondition".equals(missing.type()) || "validation".equals(missing.type())
                                || "evidence_coverage".equals(missing.type())) {
                            processTags.add(missing.key());
                        }
                        if ("node_contract".equals(missing.type()) || "api_field".equals(missing.type())) {
                            nodeTags.add(missing.key());
                        }
                    }
                }
                List<EvidenceChunk> remote = weKnoraClient.retrieveAll(new WeKnoraClient.RetrieveQuery(
                        query,
                        List.of(decision.scenario().id()),
                        processTags,
                        nodeTags,
                        List.of(),
                        8));
                if (!remote.isEmpty()) {
                    return remote;
                }
            } catch (RuntimeException ex) {
                log.warn("WeKnora retrieve failed, falling back to bundled runbooks: {}", ex.getMessage());
                if (!properties.getWeknora().isFallbackToFiles()) {
                    throw ex;
                }
            }
        }
        return fileEvidenceRetriever.retrieve(query, decision, missingItems);
    }
}
