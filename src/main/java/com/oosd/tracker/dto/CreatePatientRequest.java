package com.oosd.tracker.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreatePatientRequest(
        @NotBlank String fullName,
        @NotNull LocalDate dateOfBirth,
        String note
) {
}
