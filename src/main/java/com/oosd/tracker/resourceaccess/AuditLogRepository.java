package com.oosd.tracker.resourceaccess;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.oosd.tracker.domain.AuditEventType;
import com.oosd.tracker.domain.AuditLogEntry;

public interface AuditLogRepository extends JpaRepository<AuditLogEntry, Long> {

    List<AuditLogEntry> findAllByOrderByTimestampDescIdDesc();

    boolean existsByEventAndPatientIdAndDetails(AuditEventType event, Long patientId, String details);
}
