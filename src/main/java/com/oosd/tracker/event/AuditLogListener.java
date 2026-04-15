package com.oosd.tracker.event;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import com.oosd.tracker.domain.AuditLogEntry;
import com.oosd.tracker.resourceaccess.AuditLogRepository;

@Component
public class AuditLogListener {

    private final AuditLogRepository auditLogRepository;

    public AuditLogListener(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @EventListener
    public void onObservationEvent(ObservationEvent event) {
        AuditLogEntry entry = new AuditLogEntry();
        entry.setEvent(event.eventType());
        entry.setObservationId(event.observation().getId());
        entry.setPatientId(event.observation().getPatient().getId());
        entry.setTimestamp(event.occurredAt());
        entry.setDetails(event.details());
        auditLogRepository.save(entry);
    }
}
