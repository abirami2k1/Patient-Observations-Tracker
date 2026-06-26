package com.oosd.tracker.strategy;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import com.oosd.tracker.domain.model.AssociativeFunction;
import com.oosd.tracker.domain.model.CategoryObservation;
import com.oosd.tracker.domain.model.Measurement;
import com.oosd.tracker.domain.model.ObservationStatus;
import com.oosd.tracker.domain.model.Patient;
import com.oosd.tracker.domain.model.Phenomenon;
import com.oosd.tracker.domain.model.PhenomenonType;
import com.oosd.tracker.domain.model.Presence;

@ExtendWith(MockitoExtension.class)
class SimpleConjunctiveStrategyTest {

    private final SimpleConjunctiveStrategy strategy = new SimpleConjunctiveStrategy();

    @Test
    void evaluate_allRequiredPresent_returnsTrue() {
        Phenomenon poor = phenomenon(1L, "Poor");
        Phenomenon fever = phenomenon(2L, "Fever");
        AssociativeFunction rule = rule(Set.of(poor, fever));

        boolean result = strategy.evaluate(rule, List.of(categoryObservation(poor, Presence.PRESENT), categoryObservation(fever, Presence.PRESENT)));

        assertTrue(result);
    }

    @Test
    void evaluate_missingRequiredConcept_returnsFalse() {
        Phenomenon poor = phenomenon(1L, "Poor");
        Phenomenon fever = phenomenon(2L, "Fever");
        AssociativeFunction rule = rule(Set.of(poor, fever));

        boolean result = strategy.evaluate(rule, List.of(categoryObservation(poor, Presence.PRESENT)));

        assertFalse(result);
    }

    @Test
    void evaluate_absentObservation_returnsFalse() {
        Phenomenon poor = phenomenon(1L, "Poor");
        AssociativeFunction rule = rule(Set.of(poor));

        boolean result = strategy.evaluate(rule, List.of(categoryObservation(poor, Presence.ABSENT)));

        assertFalse(result);
    }

    @Test
    void evaluate_rejectedObservation_returnsFalse() {
        Phenomenon poor = phenomenon(1L, "Poor");
        AssociativeFunction rule = rule(Set.of(poor));
        CategoryObservation observation = categoryObservation(poor, Presence.PRESENT);
        observation.setStatus(ObservationStatus.REJECTED);

        boolean result = strategy.evaluate(rule, List.of(observation));

        assertFalse(result);
    }

    @Test
    void evaluate_nonCategoryObservationIgnored_returnsFalse() {
        Phenomenon poor = phenomenon(1L, "Poor");
        AssociativeFunction rule = rule(Set.of(poor));

        boolean result = strategy.evaluate(rule, List.of(new Measurement()));

        assertFalse(result);
    }

    private AssociativeFunction rule(Set<Phenomenon> arguments) {
        AssociativeFunction rule = new AssociativeFunction();
        rule.setArgumentConcepts(arguments);
        rule.setProductConcept(phenomenon(99L, "High Risk"));
        return rule;
    }

    private CategoryObservation categoryObservation(Phenomenon phenomenon, Presence presence) {
        CategoryObservation observation = new CategoryObservation();
        observation.setPatient(new Patient());
        observation.setPhenomenon(phenomenon);
        observation.setPresence(presence);
        observation.setStatus(ObservationStatus.ACTIVE);
        return observation;
    }

    private Phenomenon phenomenon(Long id, String name) {
        PhenomenonType type = new PhenomenonType();
        type.setId(id + 100);
        type.setName("Type " + name);

        Phenomenon phenomenon = new Phenomenon();
        phenomenon.setId(id);
        phenomenon.setName(name);
        phenomenon.setPhenomenonType(type);
        return phenomenon;
    }
}
