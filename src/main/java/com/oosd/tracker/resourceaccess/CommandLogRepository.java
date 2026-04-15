package com.oosd.tracker.resourceaccess;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.oosd.tracker.domain.CommandLogEntry;

public interface CommandLogRepository extends JpaRepository<CommandLogEntry, Long> {

    List<CommandLogEntry> findAllByOrderByExecutedAtDescIdDesc();
}
