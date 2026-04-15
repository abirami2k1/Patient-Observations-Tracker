package com.oosd.tracker.engine;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import com.oosd.tracker.domain.AssociativeFunction;
import com.oosd.tracker.domain.CategoryObservation;
import com.oosd.tracker.domain.Measurement;
import com.oosd.tracker.domain.ObservationStatus;
import com.oosd.tracker.domain.Patient;
import com.oosd.tracker.domain.Phenomenon;
import com.oosd.tracker.domain.PhenomenonType;
import com.oosd.tracker.domain.Presence;

@ExtendWith(MockitoExtension.class)
class SimpleConjunctiveStrategyTest {

    private final SimpleConjunctiveStrategy strategy = new SimpleConjunctiveStrategy();

    @Test
    void evaluate_allRequiredPresent_returnsTrue() {
        // Arrange
        Phenomenon poor = phenomenon(1L, "Poor");
        Phenomenon fever = phenomenon(2L, "Fever");
        AssociativeFunction rule = rule(Set.of(poor, fever));

        // Act
        boolean result = strategy.evaluate(rule, List.of(categoryObservation(poor, Presence.PRESENT), categoryObservation(fever, Presence.PRESENT)));

        // Assert
        assertTrue(result);
    }

    @Test
    void evaluate_missingRequiredConcept_returnsFalse() {
        // Arrange
        Phenomenon poor = phenomenon(1L, "Poor");
        Phenomenon fever = phenomenon(2L, "Fever");
        AssociativeFunction rule = rule(Set.of(poor, fever));

        // Act
        boolean result = strategy.evaluate(rule, List.of(categoryObservation(poor, Presence.PRESENT)));

        // Assert
        assertFalse(result);
    }

    @Test
    void evaluate_absentObservation_returnsFalse() {
        // Arrange
        Phenomenon poor = phenomenon(1L, "Poor");
        AssociativeFunction rule = rule(Set.of(poor));

        // Act
        boolean result = strategy.evaluate(rule, List.of(categoryObservation(poor, Presence.ABSENT)));

        // Assert
        assertFalse(result);
    }

    @Test
    void evaluate_rejectedObservation_returnsFalse() {
        // Arrange
        Phenomenon poor = phenomenon(1L, "Poor");
        AssociativeFunction rule = rule(Set.of(poor));
        CategoryObservation observation = categoryObservation(poor, Presence.PRESENT);
        observation.setStatus(ObservationStatus.REJECTED);

        // Act
        boolean result = strategy.evaluate(rule, List.of(observation));

        // Assert
        assertFalse(result);
    }

    @Test
    void evaluate_nonCategoryObservationIgnored_returnsFalse() {
        // Arrange
        Phenomenon poor = phenomenon(1L, "Poor");
        AssociativeFunction rule = rule(Set.of(poor));

        // Act
        boolean result = strategy.evaluate(rule, List.of(new Measurement()));

        // Assert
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
