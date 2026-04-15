package com.oosd.tracker.client;

import java.util.List;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.oosd.tracker.dto.InferenceResponse;
import com.oosd.tracker.manager.DiagnosisManager;

@RestController
@RequestMapping("/api/patients")
public class DiagnosisController {

    private final DiagnosisManager diagnosisManager;

    public DiagnosisController(DiagnosisManager diagnosisManager) {
        this.diagnosisManager = diagnosisManager;
    }

    @PostMapping("/{id}/evaluate")
    public List<InferenceResponse> evaluate(@PathVariable Long id) {
        return diagnosisManager.evaluateForPatient(id).stream()
                .map(phenomenon -> new InferenceResponse(
                        phenomenon.getId(),
                        phenomenon.getName(),
                        phenomenon.getPhenomenonType().getName()
                ))
                .toList();
    }
}
