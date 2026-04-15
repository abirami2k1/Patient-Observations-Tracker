package com.oosd.tracker.event;

import java.time.LocalDateTime;

import com.oosd.tracker.domain.AuditEventType;
import com.oosd.tracker.domain.Observation;

public record ObservationEvent(
        Observation observation,
        AuditEventType eventType,
        LocalDateTime occurredAt,
        String details
) {
}
