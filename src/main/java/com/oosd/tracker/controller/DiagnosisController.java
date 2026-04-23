package com.oosd.tracker.controller;

import java.util.List;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.oosd.tracker.dto.InferenceResponse;
import com.oosd.tracker.engine.DiagnosisEngine;
import com.oosd.tracker.manager.PatientManager;
import com.oosd.tracker.resource.AssociativeFunctionResourceAccess;
import com.oosd.tracker.resource.ObservationResourceAccess;

@RestController
@RequestMapping("/api/patients")
public class DiagnosisController {

    private final PatientManager patientManager;
    private final DiagnosisEngine diagnosisEngine;
    private final AssociativeFunctionResourceAccess associativeFunctionResourceAccess;
    private final ObservationResourceAccess observationResourceAccess;

    public DiagnosisController(
            PatientManager patientManager,
            DiagnosisEngine diagnosisEngine,
            AssociativeFunctionResourceAccess associativeFunctionResourceAccess,
            ObservationResourceAccess observationResourceAccess
    ) {
        this.patientManager = patientManager;
        this.diagnosisEngine = diagnosisEngine;
        this.associativeFunctionResourceAccess = associativeFunctionResourceAccess;
        this.observationResourceAccess = observationResourceAccess;
    }

    @PostMapping("/{id}/evaluate")
    public List<InferenceResponse> evaluate(@PathVariable Long id) {
        patientManager.getPatient(id);
        return diagnosisEngine.infer(
                associativeFunctionResourceAccess.findByActiveTrue(),
                observationResourceAccess.findByPatientIdOrderByRecordingTimeDescIdDesc(id)
        ).stream()
                .map(phenomenon -> new InferenceResponse(
                        phenomenon.getId(),
                        phenomenon.getName(),
                        phenomenon.getPhenomenonType().getName()
                ))
                .toList();
    }
}
