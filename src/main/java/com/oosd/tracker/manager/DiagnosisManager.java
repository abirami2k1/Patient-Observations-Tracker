package com.oosd.tracker.manager;

import java.util.List;

import org.springframework.stereotype.Service;

import com.oosd.tracker.domain.Phenomenon;
import com.oosd.tracker.engine.DiagnosisEngine;
import com.oosd.tracker.resourceaccess.AssociativeFunctionRepository;
import com.oosd.tracker.resourceaccess.ObservationRepository;

@Service
public class DiagnosisManager {

    private final DiagnosisEngine diagnosisEngine;
    private final AssociativeFunctionRepository associativeFunctionRepository;
    private final ObservationRepository observationRepository;
    private final PatientManager patientManager;

    public DiagnosisManager(
            DiagnosisEngine diagnosisEngine,
            AssociativeFunctionRepository associativeFunctionRepository,
            ObservationRepository observationRepository,
            PatientManager patientManager
    ) {
        this.diagnosisEngine = diagnosisEngine;
        this.associativeFunctionRepository = associativeFunctionRepository;
        this.observationRepository = observationRepository;
        this.patientManager = patientManager;
    }

    public List<Phenomenon> evaluateForPatient(Long patientId) {
        patientManager.getPatient(patientId);
        return diagnosisEngine.infer(
                associativeFunctionRepository.findByActiveTrue(),
                observationRepository.findByPatientIdOrderByRecordingTimeDescIdDesc(patientId)
        );
    }
}
