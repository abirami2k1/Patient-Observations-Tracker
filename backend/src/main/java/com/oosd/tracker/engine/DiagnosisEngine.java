package com.oosd.tracker.engine;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.oosd.tracker.domain.model.AssociativeFunction;
import com.oosd.tracker.domain.model.CategoryObservation;
import com.oosd.tracker.domain.model.Observation;
import com.oosd.tracker.domain.model.ObservationStatus;
import com.oosd.tracker.domain.model.Phenomenon;
import com.oosd.tracker.domain.model.Presence;
import com.oosd.tracker.strategy.DiagnosisStrategy;

@Service
public class DiagnosisEngine {

    private final DiagnosisStrategy diagnosisStrategy;
    private final InferenceObservationPreprocessor inferenceObservationPreprocessor;

    public DiagnosisEngine(
            DiagnosisStrategy diagnosisStrategy,
            InferenceObservationPreprocessor inferenceObservationPreprocessor
    ) {
        this.diagnosisStrategy = diagnosisStrategy;
        this.inferenceObservationPreprocessor = inferenceObservationPreprocessor;
    }

    public List<Phenomenon> infer(List<AssociativeFunction> rules, List<Observation> observations) {
        List<Observation> processedObservations = inferenceObservationPreprocessor.preprocess(observations);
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
