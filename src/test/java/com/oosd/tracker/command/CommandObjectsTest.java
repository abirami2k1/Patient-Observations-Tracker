package com.oosd.tracker.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.oosd.tracker.domain.CommandLogEntry;
import com.oosd.tracker.domain.Patient;
import com.oosd.tracker.dto.CreatePatientRequest;
import com.oosd.tracker.resourceaccess.CommandLogRepository;
import com.oosd.tracker.resourceaccess.PatientRepository;

@ExtendWith(MockitoExtension.class)
class CommandObjectsTest {

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private CommandLogRepository commandLogRepository;

    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

    @Test
    void createPatientCommand_execute_savesPatient() {
        // Arrange
        CreatePatientRequest request = new CreatePatientRequest("Alice", LocalDate.of(1990, 1, 1), "Note");
        CreatePatientCommand command = new CreatePatientCommand(request, patientRepository, objectMapper);
        Patient saved = new Patient();
        saved.setId(1L);
        when(patientRepository.save(org.mockito.ArgumentMatchers.any(Patient.class))).thenReturn(saved);

        // Act
        Patient result = command.execute();

        // Assert
        assertEquals(1L, result.getId());
        verify(patientRepository).save(org.mockito.ArgumentMatchers.any(Patient.class));
    }

    @Test
    void createPatientCommand_getPayload_returnsJson() {
        // Arrange
        CreatePatientRequest request = new CreatePatientRequest("Alice", LocalDate.of(1990, 1, 1), "Note");
        CreatePatientCommand command = new CreatePatientCommand(request, patientRepository, objectMapper);

        // Act
        String payload = command.getPayload();

        // Assert
        org.junit.jupiter.api.Assertions.assertTrue(payload.contains("Alice"));
    }

    @Test
    void commandLogService_execute_recordsCommandLogEntry() {
        // Arrange
        Clock clock = Clock.fixed(Instant.parse("2026-04-12T10:15:30Z"), ZoneOffset.UTC);
        CommandLogService service = new CommandLogService(commandLogRepository, clock);
        Command<String> command = new Command<>() {
            @Override
            public String execute() {
                return "ok";
            }

            @Override
            public String getCommandType() {
                return "SampleCommand";
            }

            @Override
            public String getPayload() {
                return "{\"sample\":true}";
            }
        };

        // Act
        String result = service.execute(command);

        // Assert
        assertEquals("ok", result);
        ArgumentCaptor<CommandLogEntry> captor = ArgumentCaptor.forClass(CommandLogEntry.class);
        verify(commandLogRepository).save(captor.capture());
        assertEquals("SampleCommand", captor.getValue().getCommandType());
        assertEquals("staff", captor.getValue().getUserName());
    }

    @Test
    void recordMeasurementCommand_execute_invokesOperation() {
        // Arrange
        var request = new com.oosd.tracker.dto.RecordMeasurementRequest(1L, 2L, java.math.BigDecimal.ONE, "C", null, null);
        var measurement = new com.oosd.tracker.domain.Measurement();
        RecordMeasurementCommand command = new RecordMeasurementCommand(request, objectMapper, () -> measurement);

        // Act
        var result = command.execute();

        // Assert
        assertEquals(measurement, result);
    }
}
