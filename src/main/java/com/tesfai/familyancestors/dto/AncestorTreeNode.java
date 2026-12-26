package com.tesfai.familyancestors.dto;

public record AncestorTreeNode(
        PersonSummary person,
        AncestorTreeNode father,
        AncestorTreeNode mother
) {}
