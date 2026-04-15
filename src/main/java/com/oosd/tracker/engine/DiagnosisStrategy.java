package com.oosd.tracker.engine;

import java.util.List;

import com.oosd.tracker.domain.AssociativeFunction;
import com.oosd.tracker.domain.Observation;

public interface DiagnosisStrategy {

    boolean evaluate(AssociativeFunction rule, List<Observation> patientObservations);
}
