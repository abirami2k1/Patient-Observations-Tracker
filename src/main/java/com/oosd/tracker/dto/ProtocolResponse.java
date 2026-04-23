package com.oosd.tracker.dto;

import com.oosd.tracker.domain.model.AccuracyRating;

public record ProtocolResponse(
        Long id,
        String name,
        String description,
        AccuracyRating accuracyRating
) {
}
