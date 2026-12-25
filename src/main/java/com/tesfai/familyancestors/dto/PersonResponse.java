package com.tesfai.familyancestors.dto;

import java.time.LocalDateTime;

public record PersonResponse(
        Long id,
        String firstName,
        String gender,
        Long fatherId,
        String fatherName,
        Long motherId,
        String motherName,
        String displayName,
        String biography,
        String profilePhoto,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}

