package com.oosd.tracker.dto;

import java.time.LocalDateTime;

import com.oosd.tracker.domain.model.AuditEventType;

public record AuditLogResponse(
        Long id,
        AuditEventType event,
        Long observationId,
        Long patientId,
        LocalDateTime timestamp,
        String details
) {
}
