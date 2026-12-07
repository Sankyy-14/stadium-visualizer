package com.stadiumvisualizer.backend.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class VenueConfig {

    private List<TierConfig> tiers;

    public List<TierConfig> getTiers() {
        return tiers;
    }

    public void setTiers(List<TierConfig> tiers) {
        this.tiers = tiers;
    }
}