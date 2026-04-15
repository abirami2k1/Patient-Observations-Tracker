package com.oosd.tracker.resourceaccess;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.oosd.tracker.domain.Phenomenon;

public interface PhenomenonRepository extends JpaRepository<Phenomenon, Long> {

    List<Phenomenon> findByPhenomenonTypeId(Long phenomenonTypeId);
}
