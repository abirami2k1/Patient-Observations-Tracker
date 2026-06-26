package com.oosd.tracker.processor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.oosd.tracker.domain.model.Presence;

public record ObservationRequest(
        ObservationRequestKind kind,
        Long patientId,
        Long phenomenonTypeId,
        Long phenomenonId,
        BigDecimal amount,
        String unit,
        Presence presence,
        LocalDateTime applicabilityTime,
        Long protocolId,
        LocalDateTime recordingTime,
        Long savedObservationId
) {
    public ObservationRequest withSavedObservationId(Long id) {
        return new ObservationRequest(
                kind,
                patientId,
                phenomenonTypeId,
                phenomenonId,
                amount,
                unit,
                presence,
                applicabilityTime,
                protocolId,
                recordingTime,
                id
        );
    }
}
