package com.oosd.tracker.engine;

import java.util.List;

import com.oosd.tracker.domain.Observation;

public abstract class ObservationProcessorDecorator implements ObservationProcessor {

    private final ObservationProcessor delegate;

    protected ObservationProcessorDecorator(ObservationProcessor delegate) {
        this.delegate = delegate;
    }

    @Override
    public List<Observation> process(List<Observation> observations) {
        return delegate.process(observations);
    }
}
