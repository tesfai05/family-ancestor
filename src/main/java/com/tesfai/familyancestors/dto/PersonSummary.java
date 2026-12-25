package com.tesfai.familyancestors.dto;


public record PersonSummary(
        Long id,
        String firstName,
        String displayName,
        String photoUrl
) {
}
