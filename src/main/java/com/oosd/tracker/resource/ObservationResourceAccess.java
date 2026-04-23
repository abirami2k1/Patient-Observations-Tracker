package com.oosd.tracker.resource;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.oosd.tracker.domain.model.Observation;
import com.oosd.tracker.domain.model.ObservationStatus;

public interface ObservationResourceAccess extends JpaRepository<Observation, Long> {

    List<Observation> findByPatientIdOrderByRecordingTimeDescIdDesc(Long patientId);

    List<Observation> findByPatientIdAndStatus(Long patientId, ObservationStatus status);
}
