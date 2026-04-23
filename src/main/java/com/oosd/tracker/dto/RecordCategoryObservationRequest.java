package com.oosd.tracker.dto;

import java.time.LocalDateTime;

import com.oosd.tracker.domain.model.Presence;

import jakarta.validation.constraints.NotNull;

public record RecordCategoryObservationRequest(
        @NotNull Long patientId,
        @NotNull Long phenomenonId,
        @NotNull Presence presence,
        Long protocolId,
        LocalDateTime applicabilityTime
) {
}
