package com.tesfai.familyancestors.service.impl;

import com.tesfai.familyancestors.dto.AncestorTreeNode;
import com.tesfai.familyancestors.dto.PersonSummary;
import com.tesfai.familyancestors.entity.Person;
import com.tesfai.familyancestors.repository.PersonRepository;
import jakarta.persistence.EntityNotFoundException;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AncestorService {

    private final PersonRepository personRepository;

    /**
     * Retrieves a person's upward family tree.
     *
     * Depth 1: Selected person only
     * Depth 2: Person + parents
     * Depth 3: Person + parents + grandparents
     * Depth 4: Person + parents + grandparents + great-grandparents
     */
    public AncestorTreeNode getAncestors(Long personId, int depth) {

        if (depth < 1 || depth > 10) {
            throw new IllegalArgumentException(
                    "Ancestor tree depth must be between 1 and 10."
            );
        }

        Person person = personRepository.findById(personId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Person not found with ID: " + personId
                ));

        return buildAncestorTree(
                person,
                depth,
                new HashSet<>()
        );
    }

    private AncestorTreeNode buildAncestorTree(
            Person person,
            int remainingDepth,
            Set<Long> visited) {

        if (!visited.add(person.getId())) {
            return null;
        }

        // Stop when the requested depth is reached
        if (remainingDepth <= 1) {
            return new AncestorTreeNode(
                    toSummary(person),
                    null,
                    null
            );
        }

        AncestorTreeNode father = null;
        AncestorTreeNode mother = null;

        // Build father's branch
        if (person.getFather() != null) {
            father = buildAncestorTree(
                    person.getFather(),
                    remainingDepth - 1,
                    new HashSet<>(visited)
            );
        }

        // Build mother's branch
        if (person.getMother() != null) {
            mother = buildAncestorTree(
                    person.getMother(),
                    remainingDepth - 1,
                    new HashSet<>(visited)
            );
        }

        return new AncestorTreeNode(
                toSummary(person),
                father,
                mother
        );
    }

    private PersonSummary toSummary(Person person) {

        String fatherName = person.getFather() != null
                ? person.getFather().getFirstName()
                : null;

        String displayName = person.getFirstName();

        if (fatherName != null && !fatherName.isBlank()) {
            displayName += " " + fatherName;
        }

        String photoUrl = person.getProfilePhoto() != null
                ? "/api/persons/" + person.getId() + "/photo"
                : null;

        return new PersonSummary(
                person.getId(),
                person.getFirstName(),
                displayName,
                photoUrl
        );
    }
}

