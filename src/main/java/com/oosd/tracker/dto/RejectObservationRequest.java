package com.oosd.tracker.dto;

import jakarta.validation.constraints.NotBlank;

public record RejectObservationRequest(@NotBlank String reason) {
}
