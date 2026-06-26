package com.oosd.tracker.resource;

import org.springframework.data.jpa.repository.JpaRepository;

import com.oosd.tracker.domain.model.Patient;

public interface PatientResourceAccess extends JpaRepository<Patient, Long> {
}
