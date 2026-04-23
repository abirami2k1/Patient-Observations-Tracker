package com.oosd.tracker.domain.event;

import java.time.LocalDateTime;

import org.springframework.context.ApplicationEvent;

import com.oosd.tracker.domain.model.AuditEventType;
import com.oosd.tracker.domain.model.Observation;

public class ObservationSavedEvent extends ApplicationEvent {

    private final Observation observation;
    private final AuditEventType eventType;
    private final LocalDateTime occurredAt;
    private final String details;

    public ObservationSavedEvent(
            Object source,
            Observation observation,
            AuditEventType eventType,
            LocalDateTime occurredAt,
            String details
    ) {
        super(source);
        this.observation = observation;
        this.eventType = eventType;
        this.occurredAt = occurredAt;
        this.details = details;
    }

    public Observation getObservation() {
        return observation;
    }

    public AuditEventType getEventType() {
        return eventType;
    }

    public LocalDateTime getOccurredAt() {
        return occurredAt;
    }

    public String getDetails() {
        return details;
    }
}
