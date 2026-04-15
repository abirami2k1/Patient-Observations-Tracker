package com.oosd.tracker.resourceaccess;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.oosd.tracker.domain.Observation;
import com.oosd.tracker.domain.ObservationStatus;

public interface ObservationRepository extends JpaRepository<Observation, Long> {

    List<Observation> findByPatientIdOrderByRecordingTimeDescIdDesc(Long patientId);

    List<Observation> findByPatientIdAndStatus(Long patientId, ObservationStatus status);
}
