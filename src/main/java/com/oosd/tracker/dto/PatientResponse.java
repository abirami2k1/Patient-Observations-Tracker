package com.oosd.tracker.dto;

import java.time.LocalDate;

public record PatientResponse(
        Long id,
        String fullName,
        LocalDate dateOfBirth,
        String note
) {
}
