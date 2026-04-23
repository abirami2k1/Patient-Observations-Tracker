package com.oosd.tracker.listener;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import com.oosd.tracker.domain.event.ObservationSavedEvent;
import com.oosd.tracker.domain.model.AssociativeFunction;
import com.oosd.tracker.domain.model.AuditEventType;
import com.oosd.tracker.domain.model.AuditLogEntry;
import com.oosd.tracker.domain.model.Observation;
import com.oosd.tracker.domain.model.Phenomenon;
import com.oosd.tracker.engine.DiagnosisEngine;
import com.oosd.tracker.resource.AssociativeFunctionResourceAccess;
import com.oosd.tracker.resource.AuditLogResourceAccess;
import com.oosd.tracker.resource.ObservationResourceAccess;

@Component
public class RuleEvaluationListener {

    private final DiagnosisEngine diagnosisEngine;
    private final AssociativeFunctionResourceAccess associativeFunctionResourceAccess;
    private final ObservationResourceAccess observationResourceAccess;
    private final AuditLogResourceAccess auditLogResourceAccess;
    private final Clock clock;

    public RuleEvaluationListener(
            DiagnosisEngine diagnosisEngine,
            AssociativeFunctionResourceAccess associativeFunctionResourceAccess,
            ObservationResourceAccess observationResourceAccess,
            AuditLogResourceAccess auditLogResourceAccess,
            Clock clock
    ) {
        this.diagnosisEngine = diagnosisEngine;
        this.associativeFunctionResourceAccess = associativeFunctionResourceAccess;
        this.observationResourceAccess = observationResourceAccess;
        this.auditLogResourceAccess = auditLogResourceAccess;
        this.clock = clock;
    }

    @EventListener
    public void onObservationSaved(ObservationSavedEvent event) {
        List<AssociativeFunction> rules = associativeFunctionResourceAccess.findByActiveTrue();
        List<Observation> observations = observationResourceAccess.findByPatientIdOrderByRecordingTimeDescIdDesc(
                event.getObservation().getPatient().getId()
        );
        List<Phenomenon> inferences = diagnosisEngine.infer(rules, observations);
        for (Phenomenon inference : inferences) {
            String details = "Inferred phenomenon: " + inference.getName();
            boolean alreadyLogged = auditLogResourceAccess.existsByEventAndPatientIdAndDetails(
                    AuditEventType.RULE_INFERENCE,
                    event.getObservation().getPatient().getId(),
                    details
            );
            if (!alreadyLogged) {
                AuditLogEntry entry = new AuditLogEntry();
                entry.setEvent(AuditEventType.RULE_INFERENCE);
                entry.setObservationId(event.getObservation().getId());
                entry.setPatientId(event.getObservation().getPatient().getId());
                entry.setTimestamp(LocalDateTime.now(clock));
                entry.setDetails(details);
                auditLogResourceAccess.save(entry);
            }
        }
    }
}
