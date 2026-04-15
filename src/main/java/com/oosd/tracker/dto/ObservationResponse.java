package com.oosd.tracker.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.oosd.tracker.domain.ObservationStatus;
import com.oosd.tracker.domain.Presence;

public record ObservationResponse(
        Long id,
        String observationType,
        String phenomenonType,
        BigDecimal amount,
        String unit,
        String phenomenon,
        Presence presence,
        LocalDateTime recordingTime,
        LocalDateTime applicabilityTime,
        String protocol,
        ObservationStatus status,
        String rejectionReason
) {
}
