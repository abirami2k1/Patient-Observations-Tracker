package com.oosd.tracker.resourceaccess;

import org.springframework.data.jpa.repository.JpaRepository;

import com.oosd.tracker.domain.Patient;

public interface PatientRepository extends JpaRepository<Patient, Long> {
}
