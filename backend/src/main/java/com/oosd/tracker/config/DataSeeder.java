package com.oosd.tracker.config;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.oosd.tracker.domain.model.AccuracyRating;
import com.oosd.tracker.domain.model.AssociativeFunction;
import com.oosd.tracker.domain.model.MeasurementKind;
import com.oosd.tracker.domain.model.Phenomenon;
import com.oosd.tracker.domain.model.PhenomenonType;
import com.oosd.tracker.domain.model.Protocol;
import com.oosd.tracker.resource.AssociativeFunctionResourceAccess;
import com.oosd.tracker.resource.PhenomenonResourceAccess;
import com.oosd.tracker.resource.PhenomenonTypeResourceAccess;
import com.oosd.tracker.resource.ProtocolResourceAccess;

@Configuration
public class DataSeeder {

    private static final String RULE_NAME = "Poor Condition Plus Fever";

    @Bean
    CommandLineRunner seedCatalogueAndRules(
            PhenomenonTypeResourceAccess phenomenonTypeRepository,
            PhenomenonResourceAccess phenomenonRepository,
            AssociativeFunctionResourceAccess associativeFunctionRepository,
            ProtocolResourceAccess protocolRepository
    ) {
        return args -> {
            seedPhenomenonTypes(phenomenonTypeRepository, phenomenonRepository);
            seedProtocols(protocolRepository);
            seedStarterRuleIfMissing(phenomenonTypeRepository, phenomenonRepository, associativeFunctionRepository);
        };
    }

    private void seedPhenomenonTypes(
            PhenomenonTypeResourceAccess phenomenonTypeRepository,
            PhenomenonResourceAccess phenomenonRepository
    ) {
        ensureQuantitativeType(phenomenonTypeRepository, "Body Temperature", Set.of("C", "F"));
        ensureQuantitativeType(phenomenonTypeRepository, "Blood Glucose", Set.of("mg/dL", "mmol/L"));
        ensureQuantitativeType(phenomenonTypeRepository, "Systolic Blood Pressure", Set.of("mmHg"));
        ensureQualitativeType(phenomenonTypeRepository, phenomenonRepository, "Blood Group", Set.of("A", "B", "AB", "O"));
        ensureQualitativeType(phenomenonTypeRepository, phenomenonRepository, "Structural Condition", Set.of("Good", "Fair", "Poor"));
        ensureQualitativeType(phenomenonTypeRepository, phenomenonRepository, "Symptom", Set.of("Fever", "High Risk"));
    }

    private void seedProtocols(ProtocolResourceAccess protocolRepository) {
        ensureProtocol(
                protocolRepository,
                "Standard Thermometer",
                "Standard body temperature measurement using a calibrated thermometer.",
                AccuracyRating.HIGH
        );
        ensureProtocol(
                protocolRepository,
                "Finger-Prick Glucose Test",
                "Point-of-care blood glucose measurement using a finger-prick sample.",
                AccuracyRating.MEDIUM
        );
        ensureProtocol(
                protocolRepository,
                "Rapid Visual Assessment",
                "Quick bedside qualitative assessment based on visible patient condition.",
                AccuracyRating.LOW
        );
    }

    private void seedStarterRuleIfMissing(
            PhenomenonTypeResourceAccess phenomenonTypeRepository,
            PhenomenonResourceAccess phenomenonRepository,
            AssociativeFunctionResourceAccess associativeFunctionRepository
    ) {
        if (associativeFunctionRepository.findByName(RULE_NAME).isPresent()) {
            return;
        }

        Phenomenon poor = findOrCreatePhenomenon(
                phenomenonTypeRepository,
                phenomenonRepository,
                "Structural Condition",
                "Poor"
        );
        Phenomenon fever = findOrCreatePhenomenon(
                phenomenonTypeRepository,
                phenomenonRepository,
                "Symptom",
                "Fever"
        );
        Phenomenon highRisk = findOrCreatePhenomenon(
                phenomenonTypeRepository,
                phenomenonRepository,
                "Symptom",
                "High Risk"
        );

        AssociativeFunction rule = new AssociativeFunction();
        rule.setName(RULE_NAME);
        rule.setActive(true);
        rule.setArgumentConcepts(new LinkedHashSet<>());
        rule.getArgumentConcepts().add(poor);
        rule.getArgumentConcepts().add(fever);
        rule.setProductConcept(highRisk);
        associativeFunctionRepository.save(rule);
    }

    private Phenomenon findOrCreatePhenomenon(
            PhenomenonTypeResourceAccess phenomenonTypeRepository,
            PhenomenonResourceAccess phenomenonRepository,
            String typeName,
            String phenomenonName
    ) {
        Optional<PhenomenonType> typeOpt = phenomenonTypeRepository.findByName(typeName);
        if (typeOpt.isEmpty()) {
            throw new IllegalStateException("Missing phenomenon type for rule: " + typeName);
        }
        PhenomenonType type = typeOpt.get();
        List<Phenomenon> existing = phenomenonRepository.findByPhenomenonTypeId(type.getId());
        for (Phenomenon phenomenon : existing) {
            if (phenomenonName.equals(phenomenon.getName())) {
                return phenomenon;
            }
        }
        Phenomenon created = new Phenomenon();
        created.setName(phenomenonName);
        created.setPhenomenonType(type);
        return phenomenonRepository.save(created);
    }

    private void ensureQuantitativeType(
            PhenomenonTypeResourceAccess phenomenonTypeRepository,
            String name,
            Set<String> defaultUnits
    ) {
        Optional<PhenomenonType> existing = phenomenonTypeRepository.findByName(name);
        if (existing.isEmpty()) {
            PhenomenonType type = new PhenomenonType();
            type.setName(name);
            type.setMeasurementKind(MeasurementKind.QUANTITATIVE);
            type.setAllowedUnits(new LinkedHashSet<>(defaultUnits));
            phenomenonTypeRepository.save(type);
            return;
        }
        PhenomenonType type = existing.get();
        if (type.getMeasurementKind() != MeasurementKind.QUANTITATIVE) {
            return;
        }
        LinkedHashSet<String> merged = new LinkedHashSet<>(type.getAllowedUnits());
        merged.addAll(defaultUnits);
        type.setAllowedUnits(merged);
        phenomenonTypeRepository.save(type);
    }

    private void ensureQualitativeType(
            PhenomenonTypeResourceAccess phenomenonTypeRepository,
            PhenomenonResourceAccess phenomenonRepository,
            String name,
            Set<String> phenomenaNames
    ) {
        Optional<PhenomenonType> existing = phenomenonTypeRepository.findByName(name);
        if (existing.isEmpty()) {
            PhenomenonType type = new PhenomenonType();
            type.setName(name);
            type.setMeasurementKind(MeasurementKind.QUALITATIVE);
            PhenomenonType saved = phenomenonTypeRepository.save(type);
            for (String phenomenonName : phenomenaNames) {
                Phenomenon phenomenon = new Phenomenon();
                phenomenon.setName(phenomenonName);
                phenomenon.setPhenomenonType(saved);
                phenomenonRepository.save(phenomenon);
            }
            return;
        }
        PhenomenonType type = existing.get();
        if (type.getMeasurementKind() != MeasurementKind.QUALITATIVE) {
            return;
        }
        List<Phenomenon> current = phenomenonRepository.findByPhenomenonTypeId(type.getId());
        Set<String> have = current.stream().map(Phenomenon::getName).collect(Collectors.toSet());
        for (String phenomenonName : phenomenaNames) {
            if (!have.contains(phenomenonName)) {
                Phenomenon phenomenon = new Phenomenon();
                phenomenon.setName(phenomenonName);
                phenomenon.setPhenomenonType(type);
                phenomenonRepository.save(phenomenon);
            }
        }
    }

    private void ensureProtocol(
            ProtocolResourceAccess protocolRepository,
            String name,
            String description,
            AccuracyRating accuracyRating
    ) {
        if (protocolRepository.findByName(name).isPresent()) {
            return;
        }
        Protocol protocol = new Protocol();
        protocol.setName(name);
        protocol.setDescription(description);
        protocol.setAccuracyRating(accuracyRating);
        protocolRepository.save(protocol);
    }
}
