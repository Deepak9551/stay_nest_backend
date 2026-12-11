package com.staynest.staynest_backend.dto;

import com.staynest.staynest_backend.entity.enums.Gender;

import java.time.LocalDate;

public record UpdateProfileRequestDto(
        String name,
        Gender gender,
        LocalDate dateOfBirth
) {
}
