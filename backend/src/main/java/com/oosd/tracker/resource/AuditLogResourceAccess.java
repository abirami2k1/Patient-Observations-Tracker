package com.oosd.tracker.resource;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.oosd.tracker.domain.model.AuditEventType;
import com.oosd.tracker.domain.model.AuditLogEntry;

public interface AuditLogResourceAccess extends JpaRepository<AuditLogEntry, Long> {

    List<AuditLogEntry> findAllByOrderByTimestampDescIdDesc();

    boolean existsByEventAndPatientIdAndDetails(AuditEventType event, Long patientId, String details);
}
