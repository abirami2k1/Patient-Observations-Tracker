package com.oosd.tracker.manager;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.oosd.tracker.command.CommandLogService;
import com.oosd.tracker.command.RecordCategoryObservationCommand;
import com.oosd.tracker.command.RecordMeasurementCommand;
import com.oosd.tracker.command.RejectObservationCommand;
import com.oosd.tracker.domain.AuditEventType;
import com.oosd.tracker.domain.CategoryObservation;
import com.oosd.tracker.domain.Measurement;
import com.oosd.tracker.domain.Observation;
import com.oosd.tracker.domain.ObservationStatus;
import com.oosd.tracker.domain.Patient;
import com.oosd.tracker.domain.Phenomenon;
import com.oosd.tracker.domain.PhenomenonType;
import com.oosd.tracker.domain.Protocol;
import com.oosd.tracker.dto.RecordCategoryObservationRequest;
import com.oosd.tracker.dto.RecordMeasurementRequest;
import com.oosd.tracker.dto.RejectObservationRequest;
import com.oosd.tracker.event.ObservationEvent;
import com.oosd.tracker.factory.ObservationFactory;
import com.oosd.tracker.resourceaccess.ObservationRepository;
import com.oosd.tracker.resourceaccess.PhenomenonRepository;
import com.oosd.tracker.resourceaccess.PhenomenonTypeRepository;
import com.oosd.tracker.resourceaccess.ProtocolRepository;

@Service
public class ObservationManager {

    private final ObservationRepository observationRepository;
    private final PatientManager patientManager;
    private final PhenomenonTypeRepository phenomenonTypeRepository;
    private final PhenomenonRepository phenomenonRepository;
    private final ProtocolRepository protocolRepository;
    private final ObservationFactory observationFactory;
    private final ApplicationEventPublisher eventPublisher;
    private final CommandLogService commandLogService;
    private final ObjectMapper objectMapper;
    private final Clock clock;

    public ObservationManager(
            ObservationRepository observationRepository,
            PatientManager patientManager,
            PhenomenonTypeRepository phenomenonTypeRepository,
            PhenomenonRepository phenomenonRepository,
            ProtocolRepository protocolRepository,
            ObservationFactory observationFactory,
            ApplicationEventPublisher eventPublisher,
            CommandLogService commandLogService,
            ObjectMapper objectMapper,
            Clock clock
    ) {
        this.observationRepository = observationRepository;
        this.patientManager = patientManager;
        this.phenomenonTypeRepository = phenomenonTypeRepository;
        this.phenomenonRepository = phenomenonRepository;
        this.protocolRepository = protocolRepository;
        this.observationFactory = observationFactory;
        this.eventPublisher = eventPublisher;
        this.commandLogService = commandLogService;
        this.objectMapper = objectMapper;
        this.clock = clock;
    }

    public List<Observation> listPatientObservations(Long patientId) {
        patientManager.getPatient(patientId);
        return observationRepository.findByPatientIdOrderByRecordingTimeDescIdDesc(patientId);
    }

    public Measurement recordMeasurement(RecordMeasurementRequest request) {
        RecordMeasurementCommand command = new RecordMeasurementCommand(
                request,
                objectMapper,
                () -> {
                    Patient patient = patientManager.getPatient(request.patientId());
                    PhenomenonType phenomenonType = phenomenonTypeRepository.findById(request.phenomenonTypeId())
                            .orElseThrow(() -> new NotFoundException("Phenomenon type not found"));
                    Protocol protocol = resolveProtocol(request.protocolId());
                    LocalDateTime now = LocalDateTime.now(clock);
                    Measurement measurement = observationFactory.createMeasurement(
                            patient,
                            phenomenonType,
                            request.amount(),
                            request.unit(),
                            protocol,
                            now,
                            request.applicabilityTime() != null ? request.applicabilityTime() : now
                    );
                    Measurement saved = observationRepository.save(measurement);
                    publish(saved, AuditEventType.OBSERVATION_CREATED, "Measurement recorded");
                    return saved;
                }
        );
        return commandLogService.execute(command);
    }

    public CategoryObservation recordCategoryObservation(RecordCategoryObservationRequest request) {
        RecordCategoryObservationCommand command = new RecordCategoryObservationCommand(
                request,
                objectMapper,
                () -> {
                    Patient patient = patientManager.getPatient(request.patientId());
                    Phenomenon phenomenon = phenomenonRepository.findById(request.phenomenonId())
                            .orElseThrow(() -> new NotFoundException("Phenomenon not found"));
                    Protocol protocol = resolveProtocol(request.protocolId());
                    LocalDateTime now = LocalDateTime.now(clock);
                    CategoryObservation categoryObservation = observationFactory.createCategoryObservation(
                            patient,
                            phenomenon,
                            request.presence(),
                            protocol,
                            now,
                            request.applicabilityTime() != null ? request.applicabilityTime() : now
                    );
                    CategoryObservation saved = observationRepository.save(categoryObservation);
                    publish(saved, AuditEventType.OBSERVATION_CREATED, "Category observation recorded");
                    return saved;
                }
        );
        return commandLogService.execute(command);
    }

    public Observation rejectObservation(Long observationId, RejectObservationRequest request) {
        RejectObservationCommand command = new RejectObservationCommand(
                observationId,
                request,
                objectMapper,
                () -> {
                    Observation observation = observationRepository.findById(observationId)
                            .orElseThrow(() -> new NotFoundException("Observation not found"));
                    if (observation.getStatus() == ObservationStatus.REJECTED) {
                        throw new BadRequestException("Observation is already rejected");
                    }
                    observation.setStatus(ObservationStatus.REJECTED);
                    observation.setRejectionReason(request.reason());
                    Observation saved = observationRepository.save(observation);
                    publish(saved, AuditEventType.OBSERVATION_REJECTED, request.reason());
                    return saved;
                }
        );
        return commandLogService.execute(command);
    }

    private Protocol resolveProtocol(Long protocolId) {
        if (protocolId == null) {
            return null;
        }
        return protocolRepository.findById(protocolId)
                .orElseThrow(() -> new NotFoundException("Protocol not found"));
    }

    private void publish(Observation observation, AuditEventType eventType, String details) {
        eventPublisher.publishEvent(new ObservationEvent(
                observation,
                eventType,
                LocalDateTime.now(clock),
                details
        ));
    }
}
