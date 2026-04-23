package com.oosd.tracker.manager;

import java.util.List;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.oosd.tracker.command.CommandLogService;
import com.oosd.tracker.command.CreatePatientCommand;
import com.oosd.tracker.domain.model.Patient;
import com.oosd.tracker.exception.NotFoundException;
import com.oosd.tracker.dto.CreatePatientRequest;
import com.oosd.tracker.resource.PatientResourceAccess;

@Service
public class PatientManager {

    private final PatientResourceAccess patientRepository;
    private final CommandLogService commandLogService;
    private final ObjectMapper objectMapper;

    public PatientManager(PatientResourceAccess patientRepository, CommandLogService commandLogService, ObjectMapper objectMapper) {
        this.patientRepository = patientRepository;
        this.commandLogService = commandLogService;
        this.objectMapper = objectMapper;
    }

    public List<Patient> listPatients() {
        return patientRepository.findAll();
    }

    public Patient getPatient(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Patient not found"));
    }

    public Patient createPatient(CreatePatientRequest request) {
        CreatePatientCommand command = new CreatePatientCommand(request, patientRepository, objectMapper);
        return commandLogService.execute(command);
    }
}
