package com.oosd.tracker.processor;

public abstract class ObservationProcessorDecorator implements ObservationProcessor {

    protected final ObservationProcessor delegate;

    protected ObservationProcessorDecorator(ObservationProcessor delegate) {
        this.delegate = delegate;
    }

    @Override
    public ObservationRequest process(ObservationRequest request) {
        return delegate.process(request);
    }
}
