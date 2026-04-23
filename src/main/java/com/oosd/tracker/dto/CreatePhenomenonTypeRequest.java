package com.oosd.tracker.dto;

import java.util.Set;

import com.oosd.tracker.domain.model.MeasurementKind;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreatePhenomenonTypeRequest(
        @NotBlank String name,
        @NotNull MeasurementKind measurementKind,
        Set<String> allowedUnits,
        Set<String> phenomena
) {
}
