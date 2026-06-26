package com.oosd.tracker.listener;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import com.oosd.tracker.domain.event.ObservationSavedEvent;
import com.oosd.tracker.domain.model.AuditLogEntry;
import com.oosd.tracker.resource.AuditLogResourceAccess;

@Component
public class AuditLogListener {

    private final AuditLogResourceAccess auditLogResourceAccess;

    public AuditLogListener(AuditLogResourceAccess auditLogResourceAccess) {
        this.auditLogResourceAccess = auditLogResourceAccess;
    }

    @EventListener
    public void onObservationSaved(ObservationSavedEvent event) {
        AuditLogEntry entry = new AuditLogEntry();
        entry.setEvent(event.getEventType());
        entry.setObservationId(event.getObservation().getId());
        entry.setPatientId(event.getObservation().getPatient().getId());
        entry.setTimestamp(event.getOccurredAt());
        entry.setDetails(event.getDetails());
        auditLogResourceAccess.save(entry);
    }
}
