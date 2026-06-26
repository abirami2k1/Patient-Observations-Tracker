package com.oosd.tracker.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RecordMeasurementRequest(
        @NotNull Long patientId,
        @NotNull Long phenomenonTypeId,
        @NotNull BigDecimal amount,
        @NotBlank String unit,
        Long protocolId,
        LocalDateTime applicabilityTime
) {
}
