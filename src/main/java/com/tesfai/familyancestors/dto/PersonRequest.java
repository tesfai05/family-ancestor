package com.tesfai.familyancestors.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PersonRequest (
        @NotBlank(message = "First name is required")
        @Size(max = 50)
        String firstName,
        String gender,
        Long fatherId,
        Long motherId,
        String biography,
        String profilePhoto
){}
