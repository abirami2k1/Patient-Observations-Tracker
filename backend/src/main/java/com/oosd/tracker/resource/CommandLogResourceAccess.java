package com.oosd.tracker.resource;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.oosd.tracker.domain.model.CommandLogEntry;

public interface CommandLogResourceAccess extends JpaRepository<CommandLogEntry, Long> {

    List<CommandLogEntry> findAllByOrderByExecutedAtDescIdDesc();
}
