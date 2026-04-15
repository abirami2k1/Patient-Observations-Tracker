package com.oosd.tracker.resourceaccess;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.oosd.tracker.domain.PhenomenonType;

public interface PhenomenonTypeRepository extends JpaRepository<PhenomenonType, Long> {

    Optional<PhenomenonType> findByName(String name);
}
