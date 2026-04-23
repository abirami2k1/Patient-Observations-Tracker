package com.oosd.tracker.dto;

import java.util.List;
import java.util.Set;

import com.oosd.tracker.domain.model.MeasurementKind;

public record PhenomenonTypeResponse(
        Long id,
        String name,
        MeasurementKind measurementKind,
        Set<String> allowedUnits,
        List<PhenomenonResponse> phenomena
) {
}
