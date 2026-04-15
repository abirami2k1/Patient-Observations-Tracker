package com.oosd.tracker.command;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.oosd.tracker.domain.Patient;
import com.oosd.tracker.dto.CreatePatientRequest;
import com.oosd.tracker.manager.BadRequestException;
import com.oosd.tracker.resourceaccess.PatientRepository;

public class CreatePatientCommand implements Command<Patient> {

    private final CreatePatientRequest request;
    private final PatientRepository patientRepository;
    private final ObjectMapper objectMapper;

    public CreatePatientCommand(CreatePatientRequest request, PatientRepository patientRepository, ObjectMapper objectMapper) {
        this.request = request;
        this.patientRepository = patientRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    public Patient execute() {
        Patient patient = new Patient();
        patient.setFullName(request.fullName());
        patient.setDateOfBirth(request.dateOfBirth());
        patient.setNote(request.note());
        return patientRepository.save(patient);
    }

    @Override
    public String getCommandType() {
        return "CreatePatientCommand";
    }

    @Override
    public String getPayload() {
        try {
            return objectMapper.writeValueAsString(request);
        } catch (JsonProcessingException exception) {
            throw new BadRequestException("Unable to serialize create patient command payload");
        }
    }
}
