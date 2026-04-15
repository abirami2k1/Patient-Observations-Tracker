package com.oosd.tracker.engine;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.oosd.tracker.domain.AssociativeFunction;
import com.oosd.tracker.domain.CategoryObservation;
import com.oosd.tracker.domain.Observation;
import com.oosd.tracker.domain.ObservationStatus;
import com.oosd.tracker.domain.Presence;

@Service
public class SimpleConjunctiveStrategy implements DiagnosisStrategy {

    @Override
    public boolean evaluate(AssociativeFunction rule, List<Observation> patientObservations) {
        Set<Long> presentPhenomenonIds = patientObservations.stream()
                .filter(observation -> observation.getStatus() == ObservationStatus.ACTIVE)
                .filter(CategoryObservation.class::isInstance)
                .map(CategoryObservation.class::cast)
                .filter(categoryObservation -> categoryObservation.getPresence() == Presence.PRESENT)
                .map(categoryObservation -> categoryObservation.getPhenomenon().getId())
                .collect(Collectors.toSet());

        return rule.getArgumentConcepts().stream()
                .map(concept -> concept.getId())
                .allMatch(presentPhenomenonIds::contains);
    }
}
