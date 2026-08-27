package com.broker.aibase.ontology;

import java.io.IOException;
import java.io.InputStream;
import java.util.EnumMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;

@Component
public class OntologyRepository {

    private final Map<Scenario, ProcessOntology> scenarios = new EnumMap<>(Scenario.class);

    @Autowired
    public OntologyRepository() {
        this(loadDefault());
    }

    public OntologyRepository(Map<Scenario, ProcessOntology> scenarios) {
        this.scenarios.putAll(scenarios);
    }

    public ProcessOntology require(Scenario scenario) {
        ProcessOntology ontology = scenarios.get(scenario);
        if (ontology == null) {
            throw new IllegalArgumentException("No process ontology for scenario " + scenario);
        }
        return ontology;
    }

    public Map<Scenario, ProcessOntology> all() {
        return Map.copyOf(scenarios);
    }

    private static Map<Scenario, ProcessOntology> loadDefault() {
        try (InputStream in = new ClassPathResource("ontology/process-ontology.yaml").getInputStream()) {
            ObjectMapper yaml = new ObjectMapper(new YAMLFactory());
            File file = yaml.readValue(in, File.class);
            Map<Scenario, ProcessOntology> map = new EnumMap<>(Scenario.class);
            if (file.scenarios != null) {
                file.scenarios.forEach((key, value) -> {
                    Scenario scenario = Scenario.fromId(key);
                    if (scenario != null) {
                        map.put(scenario, value);
                    }
                });
            }
            return map;
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to load process ontology", ex);
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    static class File {
        public Map<String, ProcessOntology> scenarios;
    }
}
