package com.oosd.tracker.event;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import com.oosd.tracker.domain.AuditEventType;
import com.oosd.tracker.domain.AuditLogEntry;
import com.oosd.tracker.domain.Phenomenon;
import com.oosd.tracker.manager.DiagnosisManager;
import com.oosd.tracker.resourceaccess.AuditLogRepository;

@Component
public class RuleEvaluationListener {

    private final DiagnosisManager diagnosisManager;
    private final AuditLogRepository auditLogRepository;
    private final Clock clock;

    public RuleEvaluationListener(DiagnosisManager diagnosisManager, AuditLogRepository auditLogRepository, Clock clock) {
        this.diagnosisManager = diagnosisManager;
        this.auditLogRepository = auditLogRepository;
        this.clock = clock;
    }

    @EventListener
    public void onObservationEvent(ObservationEvent event) {
        List<Phenomenon> inferences = diagnosisManager.evaluateForPatient(event.observation().getPatient().getId());
        for (Phenomenon inference : inferences) {
            String details = "Inferred phenomenon: " + inference.getName();
            boolean alreadyLogged = auditLogRepository.existsByEventAndPatientIdAndDetails(
                    AuditEventType.RULE_INFERENCE,
                    event.observation().getPatient().getId(),
                    details
            );
            if (!alreadyLogged) {
                AuditLogEntry entry = new AuditLogEntry();
                entry.setEvent(AuditEventType.RULE_INFERENCE);
                entry.setObservationId(event.observation().getId());
                entry.setPatientId(event.observation().getPatient().getId());
                entry.setTimestamp(LocalDateTime.now(clock));
                entry.setDetails(details);
                auditLogRepository.save(entry);
            }
        }
    }
}
