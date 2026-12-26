package com.tesfai.familyancestors.dto;

import java.util.List;

public record CompleteFamilyTreeResponse(
        PersonSummary person,
        AncestorTreeNode ancestors,
        FamilyTreeNode descendants,
        List<PersonSummary> siblings
) {}

