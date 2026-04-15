package com.oosd.tracker.manager;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.oosd.tracker.domain.MeasurementKind;
import com.oosd.tracker.domain.Phenomenon;
import com.oosd.tracker.domain.PhenomenonType;
import com.oosd.tracker.dto.CreatePhenomenonTypeRequest;
import com.oosd.tracker.resourceaccess.PhenomenonRepository;
import com.oosd.tracker.resourceaccess.PhenomenonTypeRepository;

@Service
public class PhenomenonTypeManager {

    private final PhenomenonTypeRepository phenomenonTypeRepository;
    private final PhenomenonRepository phenomenonRepository;

    public PhenomenonTypeManager(
            PhenomenonTypeRepository phenomenonTypeRepository,
            PhenomenonRepository phenomenonRepository
    ) {
        this.phenomenonTypeRepository = phenomenonTypeRepository;
        this.phenomenonRepository = phenomenonRepository;
    }

    public List<PhenomenonType> listPhenomenonTypes() {
        return phenomenonTypeRepository.findAll();
    }

    @Transactional
    public PhenomenonType create(CreatePhenomenonTypeRequest request) {
        validate(request);

        PhenomenonType phenomenonType = new PhenomenonType();
        phenomenonType.setName(request.name());
        phenomenonType.setMeasurementKind(request.measurementKind());
        phenomenonType.setAllowedUnits(request.measurementKind() == MeasurementKind.QUANTITATIVE
                ? normalizeSet(request.allowedUnits())
                : new LinkedHashSet<>());

        PhenomenonType savedType = phenomenonTypeRepository.save(phenomenonType);
        if (request.measurementKind() == MeasurementKind.QUALITATIVE) {
            createPhenomena(savedType, normalizeSet(request.phenomena()));
        }
        return phenomenonTypeRepository.findById(savedType.getId())
                .orElseThrow(() -> new NotFoundException("Phenomenon type not found after creation"));
    }

    @Transactional
    public PhenomenonType update(Long id, CreatePhenomenonTypeRequest request) {
        validate(request);

        PhenomenonType phenomenonType = phenomenonTypeRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Phenomenon type not found"));
        phenomenonType.setName(request.name());
        phenomenonType.setMeasurementKind(request.measurementKind());
        phenomenonType.setAllowedUnits(request.measurementKind() == MeasurementKind.QUANTITATIVE
                ? normalizeSet(request.allowedUnits())
                : new LinkedHashSet<>());
        phenomenonTypeRepository.save(phenomenonType);

        List<Phenomenon> existingPhenomena = phenomenonRepository.findByPhenomenonTypeId(id);
        phenomenonRepository.deleteAll(existingPhenomena);
        if (request.measurementKind() == MeasurementKind.QUALITATIVE) {
            createPhenomena(phenomenonType, normalizeSet(request.phenomena()));
        }

        return phenomenonTypeRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Phenomenon type not found after update"));
    }

    @Transactional
    public void delete(Long id) {
        PhenomenonType phenomenonType = phenomenonTypeRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Phenomenon type not found"));
        phenomenonRepository.deleteAll(phenomenonRepository.findByPhenomenonTypeId(id));
        phenomenonTypeRepository.delete(phenomenonType);
    }

    private void createPhenomena(PhenomenonType type, Set<String> names) {
        for (String name : names) {
            Phenomenon phenomenon = new Phenomenon();
            phenomenon.setName(name);
            phenomenon.setPhenomenonType(type);
            phenomenonRepository.save(phenomenon);
        }
    }

    private void validate(CreatePhenomenonTypeRequest request) {
        if (request.measurementKind() == MeasurementKind.QUANTITATIVE && normalizeSet(request.allowedUnits()).isEmpty()) {
            throw new BadRequestException("Quantitative phenomenon types require at least one allowed unit");
        }
        if (request.measurementKind() == MeasurementKind.QUALITATIVE && normalizeSet(request.phenomena()).isEmpty()) {
            throw new BadRequestException("Qualitative phenomenon types require at least one phenomenon");
        }
    }

    private Set<String> normalizeSet(Set<String> values) {
        Set<String> normalized = new LinkedHashSet<>();
        if (values == null) {
            return normalized;
        }
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                normalized.add(value.trim());
            }
        }
        return normalized;
    }
}
