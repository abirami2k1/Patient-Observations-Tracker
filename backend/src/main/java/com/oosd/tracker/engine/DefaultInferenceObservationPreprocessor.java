package com.oosd.tracker.engine;

import java.util.List;

import org.springframework.stereotype.Service;

import com.oosd.tracker.domain.model.Observation;

@Service
public class DefaultInferenceObservationPreprocessor implements InferenceObservationPreprocessor {

    @Override
    public List<Observation> preprocess(List<Observation> observations) {
        return observations;
    }
}
