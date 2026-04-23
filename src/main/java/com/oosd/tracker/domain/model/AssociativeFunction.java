package com.oosd.tracker.domain.model;

import java.util.LinkedHashSet;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;

@Entity
public class AssociativeFunction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(nullable = false)
    private boolean active = true;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "associative_function_arguments",
            joinColumns = @JoinColumn(name = "associative_function_id"),
            inverseJoinColumns = @JoinColumn(name = "phenomenon_id")
    )
    private Set<Phenomenon> argumentConcepts = new LinkedHashSet<>();

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "product_concept_id")
    private Phenomenon productConcept;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StrategyType strategyType = StrategyType.CONJUNCTIVE;

    @Column(nullable = true)
    private Double threshold;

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

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public Set<Phenomenon> getArgumentConcepts() {
        return argumentConcepts;
    }

    public void setArgumentConcepts(Set<Phenomenon> argumentConcepts) {
        this.argumentConcepts = argumentConcepts;
    }

    public Phenomenon getProductConcept() {
        return productConcept;
    }

    public void setProductConcept(Phenomenon productConcept) {
        this.productConcept = productConcept;
    }

    public StrategyType getStrategyType() {
        return strategyType;
    }

    public void setStrategyType(StrategyType strategyType) {
        this.strategyType = strategyType;
    }

    public Double getThreshold() {
        return threshold;
    }

    public void setThreshold(Double threshold) {
        this.threshold = threshold;
    }
}
