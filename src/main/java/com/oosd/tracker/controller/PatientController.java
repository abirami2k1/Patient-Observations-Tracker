package com.oosd.tracker.controller;

import java.util.List;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.oosd.tracker.domain.model.Patient;
import com.oosd.tracker.dto.CreatePatientRequest;
import com.oosd.tracker.dto.PatientResponse;
import com.oosd.tracker.manager.PatientManager;

import jakarta.validation.Valid;

@Validated
@RestController
@RequestMapping("/api/patients")
public class PatientController {

    private final PatientManager patientManager;

    public PatientController(PatientManager patientManager) {
        this.patientManager = patientManager;
    }

    @GetMapping
    public List<PatientResponse> listPatients() {
        return patientManager.listPatients().stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public PatientResponse getPatient(@PathVariable Long id) {
        return toResponse(patientManager.getPatient(id));
    }

    @PostMapping
    public PatientResponse createPatient(@Valid @RequestBody CreatePatientRequest request) {
        return toResponse(patientManager.createPatient(request));
    }

    private PatientResponse toResponse(Patient patient) {
        return new PatientResponse(
                patient.getId(),
                patient.getFullName(),
                patient.getDateOfBirth(),
                patient.getNote()
        );
    }
}
