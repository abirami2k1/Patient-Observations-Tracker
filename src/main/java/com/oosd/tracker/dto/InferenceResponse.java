package com.oosd.tracker.dto;

public record InferenceResponse(
        Long phenomenonId,
        String phenomenonName,
        String phenomenonTypeName
) {
}
