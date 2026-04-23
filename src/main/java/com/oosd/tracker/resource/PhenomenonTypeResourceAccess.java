package com.oosd.tracker.resource;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.oosd.tracker.domain.model.PhenomenonType;

public interface PhenomenonTypeResourceAccess extends JpaRepository<PhenomenonType, Long> {

    Optional<PhenomenonType> findByName(String name);
}
