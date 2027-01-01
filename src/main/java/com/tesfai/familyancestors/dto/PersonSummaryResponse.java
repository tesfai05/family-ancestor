package com.tesfai.familyancestors.dto;

public record PersonSummaryResponse(
        Long id,
        String firstName,
        String displayName,
        String profilePhoto
) {}
