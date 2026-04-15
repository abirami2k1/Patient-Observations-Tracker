package com.oosd.tracker.engine;

import java.util.List;

import org.springframework.stereotype.Service;

import com.oosd.tracker.domain.Observation;

@Service
public class DefaultObservationProcessor implements ObservationProcessor {

    @Override
    public List<Observation> process(List<Observation> observations) {
        return observations;
    }
}
