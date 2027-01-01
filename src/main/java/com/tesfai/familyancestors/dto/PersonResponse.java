package com.tesfai.familyancestors.dto;

import java.time.LocalDateTime;
import java.util.Set;

public record PersonResponse(
        Long id,
        String firstName,
        String gender,

        Long fatherId,
        String fatherName,

        Long motherId,
        String motherName,

        Set<PersonSummaryResponse> spouses,
        Set<PersonSummaryResponse> children,
        Set<PersonSummaryResponse> siblings,

        String displayName,
        String biography,
        String profilePhoto,

        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}

