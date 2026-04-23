package com.oosd.tracker.resource;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.oosd.tracker.domain.model.AssociativeFunction;

public interface AssociativeFunctionResourceAccess extends JpaRepository<AssociativeFunction, Long> {

    List<AssociativeFunction> findByActiveTrue();

    Optional<AssociativeFunction> findByName(String name);
}
