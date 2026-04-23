package com.oosd.tracker.listener;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.oosd.tracker.domain.event.ObservationSavedEvent;
import com.oosd.tracker.domain.model.AuditEventType;
import com.oosd.tracker.domain.model.AuditLogEntry;
import com.oosd.tracker.domain.model.CategoryObservation;
import com.oosd.tracker.domain.model.Patient;
import com.oosd.tracker.domain.model.Phenomenon;
import com.oosd.tracker.domain.model.PhenomenonType;
import com.oosd.tracker.engine.DiagnosisEngine;
import com.oosd.tracker.resource.AuditLogResourceAccess;
import com.oosd.tracker.resource.AssociativeFunctionResourceAccess;
import com.oosd.tracker.resource.ObservationResourceAccess;

@ExtendWith(MockitoExtension.class)
class ListenerTest {

    @Mock
    private AuditLogResourceAccess auditLogResourceAccess;

    @Mock
    private DiagnosisEngine diagnosisEngine;

    @Mock
    private AssociativeFunctionResourceAccess associativeFunctionResourceAccess;

    @Mock
    private ObservationResourceAccess observationResourceAccess;

    @Test
    void auditLogListener_onObservationEvent_savesAuditEntry() {
        AuditLogListener listener = new AuditLogListener(auditLogResourceAccess);
        ObservationSavedEvent event = new ObservationSavedEvent(
                listener,
                observation(1L),
                AuditEventType.OBSERVATION_CREATED,
                LocalDateTime.of(2026, 4, 12, 12, 0),
                "created"
        );

        listener.onObservationSaved(event);

        ArgumentCaptor<AuditLogEntry> captor = ArgumentCaptor.forClass(AuditLogEntry.class);
        verify(auditLogResourceAccess).save(captor.capture());
        assertEquals(AuditEventType.OBSERVATION_CREATED, captor.getValue().getEvent());
        assertEquals(1L, captor.getValue().getPatientId());
    }

    @Test
    void ruleEvaluationListener_newInference_savesInferenceAuditEntry() {
        Clock clock = Clock.fixed(Instant.parse("2026-04-12T12:00:00Z"), ZoneOffset.UTC);
        RuleEvaluationListener listener = new RuleEvaluationListener(
                diagnosisEngine,
                associativeFunctionResourceAccess,
                observationResourceAccess,
                auditLogResourceAccess,
                clock
        );
        ObservationSavedEvent event = new ObservationSavedEvent(
                listener,
                observation(1L),
                AuditEventType.OBSERVATION_CREATED,
                LocalDateTime.of(2026, 4, 12, 12, 0),
                "created"
        );
        when(associativeFunctionResourceAccess.findByActiveTrue()).thenReturn(List.of());
        when(observationResourceAccess.findByPatientIdOrderByRecordingTimeDescIdDesc(1L)).thenReturn(List.of());
        when(diagnosisEngine.infer(anyList(), anyList())).thenReturn(List.of(phenomenon(9L, "High Risk")));
        when(auditLogResourceAccess.existsByEventAndPatientIdAndDetails(AuditEventType.RULE_INFERENCE, 1L,
                "Inferred phenomenon: High Risk")).thenReturn(false);

        listener.onObservationSaved(event);

        ArgumentCaptor<AuditLogEntry> captor = ArgumentCaptor.forClass(AuditLogEntry.class);
        verify(auditLogResourceAccess).save(captor.capture());
        assertEquals(AuditEventType.RULE_INFERENCE, captor.getValue().getEvent());
        assertEquals("Inferred phenomenon: High Risk", captor.getValue().getDetails());
    }

    @Test
    void ruleEvaluationListener_duplicateInference_doesNotSaveEntry() {
        Clock clock = Clock.fixed(Instant.parse("2026-04-12T12:00:00Z"), ZoneOffset.UTC);
        RuleEvaluationListener listener = new RuleEvaluationListener(
                diagnosisEngine,
                associativeFunctionResourceAccess,
                observationResourceAccess,
                auditLogResourceAccess,
                clock
        );
        ObservationSavedEvent event = new ObservationSavedEvent(
                listener,
                observation(1L),
                AuditEventType.OBSERVATION_CREATED,
                LocalDateTime.of(2026, 4, 12, 12, 0),
                "created"
        );
        when(associativeFunctionResourceAccess.findByActiveTrue()).thenReturn(List.of());
        when(observationResourceAccess.findByPatientIdOrderByRecordingTimeDescIdDesc(1L)).thenReturn(List.of());
        when(diagnosisEngine.infer(anyList(), anyList())).thenReturn(List.of(phenomenon(9L, "High Risk")));
        when(auditLogResourceAccess.existsByEventAndPatientIdAndDetails(AuditEventType.RULE_INFERENCE, 1L,
                "Inferred phenomenon: High Risk")).thenReturn(true);

        listener.onObservationSaved(event);

        verify(diagnosisEngine).infer(anyList(), anyList());
    }

    private CategoryObservation observation(Long patientId) {
        Patient patient = new Patient();
        patient.setId(patientId);
        CategoryObservation observation = new CategoryObservation();
        observation.setId(11L);
        observation.setPatient(patient);
        observation.setPhenomenon(phenomenon(4L, "Poor"));
        return observation;
    }

    private Phenomenon phenomenon(Long id, String name) {
        PhenomenonType type = new PhenomenonType();
        type.setId(id + 100);
        type.setName("Type");
        Phenomenon phenomenon = new Phenomenon();
        phenomenon.setId(id);
        phenomenon.setName(name);
        phenomenon.setPhenomenonType(type);
        return phenomenon;
    }
}
