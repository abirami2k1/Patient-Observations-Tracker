package com.oosd.tracker.resourceaccess;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.oosd.tracker.domain.AssociativeFunction;

public interface AssociativeFunctionRepository extends JpaRepository<AssociativeFunction, Long> {

    List<AssociativeFunction> findByActiveTrue();

    Optional<AssociativeFunction> findByName(String name);
}
