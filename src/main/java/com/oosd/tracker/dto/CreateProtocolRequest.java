package com.oosd.tracker.dto;

import com.oosd.tracker.domain.AccuracyRating;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateProtocolRequest(
        @NotBlank String name,
        String description,
        @NotNull AccuracyRating accuracyRating
) {
}
