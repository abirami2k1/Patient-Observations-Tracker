package com.oosd.tracker.manager;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.oosd.tracker.domain.model.MeasurementKind;
import com.oosd.tracker.domain.model.Phenomenon;
import com.oosd.tracker.domain.model.PhenomenonType;
import com.oosd.tracker.domain.model.Protocol;
import com.oosd.tracker.dto.CreatePhenomenonTypeRequest;
import com.oosd.tracker.dto.CreateProtocolRequest;
import com.oosd.tracker.exception.BadRequestException;
import com.oosd.tracker.exception.NotFoundException;
import com.oosd.tracker.resource.PhenomenonResourceAccess;
import com.oosd.tracker.resource.PhenomenonTypeResourceAccess;
import com.oosd.tracker.resource.ProtocolResourceAccess;

@Service
public class CatalogueManager {

    private final PhenomenonTypeResourceAccess phenomenonTypeResourceAccess;
    private final PhenomenonResourceAccess phenomenonResourceAccess;
    private final ProtocolResourceAccess protocolResourceAccess;

    public CatalogueManager(
            PhenomenonTypeResourceAccess phenomenonTypeResourceAccess,
            PhenomenonResourceAccess phenomenonResourceAccess,
            ProtocolResourceAccess protocolResourceAccess
    ) {
        this.phenomenonTypeResourceAccess = phenomenonTypeResourceAccess;
        this.phenomenonResourceAccess = phenomenonResourceAccess;
        this.protocolResourceAccess = protocolResourceAccess;
    }

    public List<PhenomenonType> listPhenomenonTypes() {
        return phenomenonTypeResourceAccess.findAll();
    }

    @Transactional
    public PhenomenonType createPhenomenonType(CreatePhenomenonTypeRequest request) {
        validatePhenomenonType(request);

        PhenomenonType phenomenonType = new PhenomenonType();
        phenomenonType.setName(request.name());
        phenomenonType.setMeasurementKind(request.measurementKind());
        phenomenonType.setAllowedUnits(request.measurementKind() == MeasurementKind.QUANTITATIVE
                ? normalizeSet(request.allowedUnits())
                : new LinkedHashSet<>());

        PhenomenonType savedType = phenomenonTypeResourceAccess.save(phenomenonType);
        if (request.measurementKind() == MeasurementKind.QUALITATIVE) {
            createPhenomena(savedType, normalizeSet(request.phenomena()));
        }
        return phenomenonTypeResourceAccess.findById(savedType.getId())
                .orElseThrow(() -> new NotFoundException("Phenomenon type not found after creation"));
    }

    @Transactional
    public PhenomenonType updatePhenomenonType(Long id, CreatePhenomenonTypeRequest request) {
        validatePhenomenonType(request);

        PhenomenonType phenomenonType = phenomenonTypeResourceAccess.findById(id)
                .orElseThrow(() -> new NotFoundException("Phenomenon type not found"));
        phenomenonType.setName(request.name());
        phenomenonType.setMeasurementKind(request.measurementKind());
        phenomenonType.setAllowedUnits(request.measurementKind() == MeasurementKind.QUANTITATIVE
                ? normalizeSet(request.allowedUnits())
                : new LinkedHashSet<>());
        phenomenonTypeResourceAccess.save(phenomenonType);

        List<Phenomenon> existingPhenomena = phenomenonResourceAccess.findByPhenomenonTypeId(id);
        phenomenonResourceAccess.deleteAll(existingPhenomena);
        if (request.measurementKind() == MeasurementKind.QUALITATIVE) {
            createPhenomena(phenomenonType, normalizeSet(request.phenomena()));
        }

        return phenomenonTypeResourceAccess.findById(id)
                .orElseThrow(() -> new NotFoundException("Phenomenon type not found after update"));
    }

    @Transactional
    public void deletePhenomenonType(Long id) {
        PhenomenonType phenomenonType = phenomenonTypeResourceAccess.findById(id)
                .orElseThrow(() -> new NotFoundException("Phenomenon type not found"));
        phenomenonResourceAccess.deleteAll(phenomenonResourceAccess.findByPhenomenonTypeId(id));
        phenomenonTypeResourceAccess.delete(phenomenonType);
    }

    public List<Protocol> listProtocols() {
        return protocolResourceAccess.findAll();
    }

    public Protocol getProtocol(Long id) {
        return protocolResourceAccess.findById(id)
                .orElseThrow(() -> new NotFoundException("Protocol not found"));
    }

    public Protocol createProtocol(CreateProtocolRequest request) {
        Protocol protocol = new Protocol();
        protocol.setName(request.name());
        protocol.setDescription(request.description());
        protocol.setAccuracyRating(request.accuracyRating());
        return protocolResourceAccess.save(protocol);
    }

    public Protocol updateProtocol(Long id, CreateProtocolRequest request) {
        Protocol protocol = getProtocol(id);
        protocol.setName(request.name());
        protocol.setDescription(request.description());
        protocol.setAccuracyRating(request.accuracyRating());
        return protocolResourceAccess.save(protocol);
    }

    public void deleteProtocol(Long id) {
        protocolResourceAccess.delete(getProtocol(id));
    }

    private void createPhenomena(PhenomenonType type, Set<String> names) {
        for (String name : names) {
            Phenomenon phenomenon = new Phenomenon();
            phenomenon.setName(name);
            phenomenon.setPhenomenonType(type);
            phenomenonResourceAccess.save(phenomenon);
        }
    }

    private void validatePhenomenonType(CreatePhenomenonTypeRequest request) {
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
