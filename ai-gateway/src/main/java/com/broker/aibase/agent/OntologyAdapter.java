package com.broker.aibase.agent;

import org.springframework.stereotype.Component;

import com.broker.aibase.ontology.OntologyRepository;
import com.broker.aibase.ontology.ProcessOntology;
import com.broker.aibase.ontology.Scenario;

@Component
public class OntologyAdapter {

    private final OntologyRepository repository;

    public OntologyAdapter(OntologyRepository repository) {
        this.repository = repository;
    }

    public ProcessOntology load(Scenario scenario) {
        return repository.require(scenario);
    }
}
