package com.oosd.tracker.manager;

import java.util.List;

import org.springframework.stereotype.Service;

import com.oosd.tracker.command.CommandLogService;
import com.oosd.tracker.domain.AuditLogEntry;
import com.oosd.tracker.domain.CommandLogEntry;
import com.oosd.tracker.resourceaccess.AuditLogRepository;

@Service
public class LogManager {

    private final CommandLogService commandLogService;
    private final AuditLogRepository auditLogRepository;

    public LogManager(CommandLogService commandLogService, AuditLogRepository auditLogRepository) {
        this.commandLogService = commandLogService;
        this.auditLogRepository = auditLogRepository;
    }

    public List<CommandLogEntry> getCommandLog() {
        return commandLogService.listEntries();
    }

    public List<AuditLogEntry> getAuditLog() {
        return auditLogRepository.findAllByOrderByTimestampDescIdDesc();
    }
}
