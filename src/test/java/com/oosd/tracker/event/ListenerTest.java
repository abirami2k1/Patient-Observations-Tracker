package com.oosd.tracker.event;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.oosd.tracker.domain.AuditEventType;
import com.oosd.tracker.domain.AuditLogEntry;
import com.oosd.tracker.domain.CategoryObservation;
import com.oosd.tracker.domain.Patient;
import com.oosd.tracker.domain.Phenomenon;
import com.oosd.tracker.domain.PhenomenonType;
import com.oosd.tracker.manager.DiagnosisManager;
import com.oosd.tracker.resourceaccess.AuditLogRepository;

@ExtendWith(MockitoExtension.class)
class ListenerTest {

    @Mock
    private AuditLogRepository auditLogRepository;

    @Mock
    private DiagnosisManager diagnosisManager;

    @Test
    void auditLogListener_onObservationEvent_savesAuditEntry() {
        // Arrange
        AuditLogListener listener = new AuditLogListener(auditLogRepository);
        ObservationEvent event = new ObservationEvent(observation(1L), AuditEventType.OBSERVATION_CREATED,
                LocalDateTime.of(2026, 4, 12, 12, 0), "created");

        // Act
        listener.onObservationEvent(event);

        // Assert
        ArgumentCaptor<AuditLogEntry> captor = ArgumentCaptor.forClass(AuditLogEntry.class);
        verify(auditLogRepository).save(captor.capture());
        assertEquals(AuditEventType.OBSERVATION_CREATED, captor.getValue().getEvent());
        assertEquals(1L, captor.getValue().getPatientId());
    }

    @Test
    void ruleEvaluationListener_newInference_savesInferenceAuditEntry() {
        // Arrange
        Clock clock = Clock.fixed(Instant.parse("2026-04-12T12:00:00Z"), ZoneOffset.UTC);
        RuleEvaluationListener listener = new RuleEvaluationListener(diagnosisManager, auditLogRepository, clock);
        ObservationEvent event = new ObservationEvent(observation(1L), AuditEventType.OBSERVATION_CREATED,
                LocalDateTime.of(2026, 4, 12, 12, 0), "created");
        when(diagnosisManager.evaluateForPatient(1L)).thenReturn(List.of(phenomenon(9L, "High Risk")));
        when(auditLogRepository.existsByEventAndPatientIdAndDetails(AuditEventType.RULE_INFERENCE, 1L,
                "Inferred phenomenon: High Risk")).thenReturn(false);

        // Act
        listener.onObservationEvent(event);

        // Assert
        ArgumentCaptor<AuditLogEntry> captor = ArgumentCaptor.forClass(AuditLogEntry.class);
        verify(auditLogRepository).save(captor.capture());
        assertEquals(AuditEventType.RULE_INFERENCE, captor.getValue().getEvent());
        assertEquals("Inferred phenomenon: High Risk", captor.getValue().getDetails());
    }

    @Test
    void ruleEvaluationListener_duplicateInference_doesNotSaveEntry() {
        // Arrange
        Clock clock = Clock.fixed(Instant.parse("2026-04-12T12:00:00Z"), ZoneOffset.UTC);
        RuleEvaluationListener listener = new RuleEvaluationListener(diagnosisManager, auditLogRepository, clock);
        ObservationEvent event = new ObservationEvent(observation(1L), AuditEventType.OBSERVATION_CREATED,
                LocalDateTime.of(2026, 4, 12, 12, 0), "created");
        when(diagnosisManager.evaluateForPatient(1L)).thenReturn(List.of(phenomenon(9L, "High Risk")));
        when(auditLogRepository.existsByEventAndPatientIdAndDetails(AuditEventType.RULE_INFERENCE, 1L,
                "Inferred phenomenon: High Risk")).thenReturn(true);

        // Act
        listener.onObservationEvent(event);

        // Assert
        verify(diagnosisManager).evaluateForPatient(1L);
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
