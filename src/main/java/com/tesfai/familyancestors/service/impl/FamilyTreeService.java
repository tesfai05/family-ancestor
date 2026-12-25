package com.tesfai.familyancestors.service.impl;

import com.tesfai.familyancestors.dto.FamilyTreeNode;
import com.tesfai.familyancestors.dto.PersonSummary;
import com.tesfai.familyancestors.entity.Person;
import com.tesfai.familyancestors.repository.PersonRepository;
import jakarta.persistence.EntityNotFoundException;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FamilyTreeService {

    private final PersonRepository personRepository;

    public FamilyTreeNode getFamilyTree(Long personId, int depth) {

        if (depth < 1 || depth > 10) {
            throw new IllegalArgumentException(
                    "Tree depth must be between 1 and 10."
            );
        }

        Person root = personRepository.findById(personId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Person not found with ID: " + personId
                ));

        return buildTree(root, depth, new HashSet<>());
    }

    private FamilyTreeNode buildTree(
            Person person,
            int remainingDepth,
            Set<Long> visited) {

        if (!visited.add(person.getId())) {
            return null;
        }

        String fatherName = person.getFather() != null
                ? person.getFather().getFirstName()
                : null;

        String displayName = person.getFirstName()
                + (fatherName != null ? " " + fatherName : "");

        List<PersonSummary> spouses = person.getSpouses()
                .stream()
                .map(this::toSummary)
                .toList();

        List<FamilyTreeNode> children = remainingDepth <= 1
                ? List.of()
                : personRepository.findChildrenByParentId(person.getId())
                .stream()
                .filter(child -> !visited.contains(child.getId()))
                .map(child -> buildTree(
                        child,
                        remainingDepth - 1,
                        visited
                ))
                .filter(java.util.Objects::nonNull)
                .toList();

        return new FamilyTreeNode(
                person.getId(),
                person.getFirstName(),
                displayName,
                person.getGender(),
                person.getProfilePhoto() != null
                        ? "/api/persons/" + person.getId() + "/photo"
                        : null,
                person.getFather() != null
                        ? person.getFather().getId() : null,
                person.getMother() != null
                        ? person.getMother().getId() : null,
                spouses,
                children
        );
    }

    private PersonSummary toSummary(Person person) {

        String fatherName = person.getFather() != null
                ? person.getFather().getFirstName()
                : null;

        String displayName = person.getFirstName()
                + (fatherName != null ? " " + fatherName : "");

        return new PersonSummary(
                person.getId(),
                person.getFirstName(),
                displayName,
                person.getProfilePhoto() != null
                        ? "/api/persons/" + person.getId() + "/photo"
                        : null
        );
    }

    public List<PersonSummary> getSiblings(Long personId) {

        if (!personRepository.existsById(personId)) {
            throw new EntityNotFoundException(
                    "Person not found with ID: " + personId
            );
        }

        return personRepository.findSiblings(personId)
                .stream()
                .map(this::toSummary)
                .toList();
    }
}