package com.oosd.tracker.domain.model;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
@DiscriminatorValue("MEASUREMENT")
public class Measurement extends Observation {

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "measurement_phenomenon_type_id", nullable = true)
    private PhenomenonType phenomenonType;

    @Column(nullable = true, precision = 12, scale = 4)
    private BigDecimal amount;

    @Column(nullable = true)
    private String unit;

    public PhenomenonType getPhenomenonType() {
        return phenomenonType;
    }

    public void setPhenomenonType(PhenomenonType phenomenonType) {
        this.phenomenonType = phenomenonType;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }
}
