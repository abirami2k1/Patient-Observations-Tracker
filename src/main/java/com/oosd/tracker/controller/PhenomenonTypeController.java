package com.oosd.tracker.controller;

import java.util.Comparator;
import java.util.List;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.oosd.tracker.domain.model.PhenomenonType;
import com.oosd.tracker.dto.CreatePhenomenonTypeRequest;
import com.oosd.tracker.dto.PhenomenonResponse;
import com.oosd.tracker.dto.PhenomenonTypeResponse;
import com.oosd.tracker.manager.CatalogueManager;

import jakarta.validation.Valid;

@Validated
@RestController
@RequestMapping("/api/phenomenon-types")
public class PhenomenonTypeController {

    private final CatalogueManager catalogueManager;

    public PhenomenonTypeController(CatalogueManager catalogueManager) {
        this.catalogueManager = catalogueManager;
    }

    @GetMapping
    public List<PhenomenonTypeResponse> listPhenomenonTypes() {
        return catalogueManager.listPhenomenonTypes().stream()
                .map(this::toResponse)
                .toList();
    }

    @PostMapping
    public PhenomenonTypeResponse create(@Valid @RequestBody CreatePhenomenonTypeRequest request) {
        return toResponse(catalogueManager.createPhenomenonType(request));
    }

    @PutMapping("/{id}")
    public PhenomenonTypeResponse update(@PathVariable Long id, @Valid @RequestBody CreatePhenomenonTypeRequest request) {
        return toResponse(catalogueManager.updatePhenomenonType(id, request));
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        catalogueManager.deletePhenomenonType(id);
    }

    private PhenomenonTypeResponse toResponse(PhenomenonType phenomenonType) {
        return new PhenomenonTypeResponse(
                phenomenonType.getId(),
                phenomenonType.getName(),
                phenomenonType.getMeasurementKind(),
                phenomenonType.getAllowedUnits(),
                phenomenonType.getPhenomena().stream()
                        .sorted(Comparator.comparing(phenomenon -> phenomenon.getName().toLowerCase()))
                        .map(phenomenon -> new PhenomenonResponse(phenomenon.getId(), phenomenon.getName()))
                        .toList()
        );
    }
}
