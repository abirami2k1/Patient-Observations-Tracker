package com.oosd.tracker.engine;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.oosd.tracker.domain.AssociativeFunction;
import com.oosd.tracker.domain.CategoryObservation;
import com.oosd.tracker.domain.Observation;
import com.oosd.tracker.domain.ObservationStatus;
import com.oosd.tracker.domain.Phenomenon;
import com.oosd.tracker.domain.Presence;

@Service
public class DiagnosisEngine {

    private final DiagnosisStrategy diagnosisStrategy;
    private final ObservationProcessor observationProcessor;

    public DiagnosisEngine(DiagnosisStrategy diagnosisStrategy, ObservationProcessor observationProcessor) {
        this.diagnosisStrategy = diagnosisStrategy;
        this.observationProcessor = observationProcessor;
    }

    public List<Phenomenon> infer(List<AssociativeFunction> rules, List<Observation> observations) {
        List<Observation> processedObservations = observationProcessor.process(observations);
        Set<Long> alreadyPresent = processedObservations.stream()
                .filter(observation -> observation.getStatus() == ObservationStatus.ACTIVE)
                .filter(CategoryObservation.class::isInstance)
                .map(CategoryObservation.class::cast)
                .filter(categoryObservation -> categoryObservation.getPresence() == Presence.PRESENT)
                .map(categoryObservation -> categoryObservation.getPhenomenon().getId())
                .collect(Collectors.toSet());

        return rules.stream()
                .filter(AssociativeFunction::isActive)
                .filter(rule -> diagnosisStrategy.evaluate(rule, processedObservations))
                .map(AssociativeFunction::getProductConcept)
                .filter(product -> !alreadyPresent.contains(product.getId()))
                .distinct()
                .toList();
    }
}
