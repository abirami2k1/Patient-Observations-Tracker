package com.oosd.tracker.engine;

import java.util.List;

import com.oosd.tracker.domain.model.Observation;

/**
 * Pre-processes observations before rule evaluation (Week 2 may add filtering here).
 */
public interface InferenceObservationPreprocessor {

    List<Observation> preprocess(List<Observation> observations);
}
