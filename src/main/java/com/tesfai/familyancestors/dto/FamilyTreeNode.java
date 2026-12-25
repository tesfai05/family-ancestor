package com.tesfai.familyancestors.dto;

import java.util.List;

public record FamilyTreeNode(
        Long id,
        String firstName,
        String displayName,
        String gender,
        String photoUrl,
        Long fatherId,
        Long motherId,
        List<PersonSummary> spouses,
        List<FamilyTreeNode> children
) {
}
