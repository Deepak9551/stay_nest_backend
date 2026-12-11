package com.staynest.staynest_backend.dto;

import com.staynest.staynest_backend.entity.enums.Gender;

import java.time.LocalDate;

public record UserDto(
        Long id,
        String name,
        String email,
        LocalDate dateOfBirth,
        Gender gender
) {
}
