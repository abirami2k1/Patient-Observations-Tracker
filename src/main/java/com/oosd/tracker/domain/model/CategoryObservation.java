package com.oosd.tracker.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
@DiscriminatorValue("CATEGORY")
public class CategoryObservation extends Observation {

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "phenomenon_id", nullable = true)
    private Phenomenon phenomenon;

    @Enumerated(EnumType.STRING)
    @Column(nullable = true)
    private Presence presence;

    public Phenomenon getPhenomenon() {
        return phenomenon;
    }

    public void setPhenomenon(Phenomenon phenomenon) {
        this.phenomenon = phenomenon;
    }

    public Presence getPresence() {
        return presence;
    }

    public void setPresence(Presence presence) {
        this.presence = presence;
    }
}
