package com.oosd.tracker.resourceaccess;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.oosd.tracker.domain.Protocol;

public interface ProtocolRepository extends JpaRepository<Protocol, Long> {

    Optional<Protocol> findByName(String name);
}
