package com.oosd.tracker.domain.model;

import java.util.LinkedHashSet;
import java.util.Set;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;

@Entity
public class PhenomenonType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MeasurementKind measurementKind;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "phenomenon_type_units", joinColumns = @JoinColumn(name = "phenomenon_type_id"))
    @Column(name = "unit_name")
    private Set<String> allowedUnits = new LinkedHashSet<>();

    @OneToMany(mappedBy = "phenomenonType", fetch = FetchType.EAGER)
    private Set<Phenomenon> phenomena = new LinkedHashSet<>();

    @Column(nullable = true)
    private Double normalMin;

    @Column(nullable = true)
    private Double normalMax;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public MeasurementKind getMeasurementKind() {
        return measurementKind;
    }

    public void setMeasurementKind(MeasurementKind measurementKind) {
        this.measurementKind = measurementKind;
    }

    public Set<String> getAllowedUnits() {
        return allowedUnits;
    }

    public void setAllowedUnits(Set<String> allowedUnits) {
        this.allowedUnits = allowedUnits;
    }

    public Set<Phenomenon> getPhenomena() {
        return phenomena;
    }

    public void setPhenomena(Set<Phenomenon> phenomena) {
        this.phenomena = phenomena;
    }

    public Double getNormalMin() {
        return normalMin;
    }

    public void setNormalMin(Double normalMin) {
        this.normalMin = normalMin;
    }

    public Double getNormalMax() {
        return normalMax;
    }

    public void setNormalMax(Double normalMax) {
        this.normalMax = normalMax;
    }
}
