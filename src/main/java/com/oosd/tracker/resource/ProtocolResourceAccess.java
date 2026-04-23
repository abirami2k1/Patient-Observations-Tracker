package com.oosd.tracker.resource;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.oosd.tracker.domain.model.Protocol;

public interface ProtocolResourceAccess extends JpaRepository<Protocol, Long> {

    Optional<Protocol> findByName(String name);
}
