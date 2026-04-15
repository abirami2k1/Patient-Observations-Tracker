package com.oosd.tracker.engine;

import java.util.List;

import com.oosd.tracker.domain.Observation;

public interface ObservationProcessor {

    List<Observation> process(List<Observation> observations);
}
