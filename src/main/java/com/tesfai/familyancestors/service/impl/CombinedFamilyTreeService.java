package com.tesfai.familyancestors.service.impl;


import com.tesfai.familyancestors.dto.AncestorTreeNode;
import com.tesfai.familyancestors.dto.CompleteFamilyTreeResponse;
import com.tesfai.familyancestors.dto.FamilyTreeNode;
import com.tesfai.familyancestors.dto.PersonSummary;
import com.tesfai.familyancestors.entity.Person;
import com.tesfai.familyancestors.repository.PersonRepository;
import jakarta.persistence.EntityNotFoundException;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CombinedFamilyTreeService {

    private final PersonRepository personRepository;
    private final AncestorService ancestorService;
    private final FamilyTreeService familyTreeService;

    /**
     * Retrieves the complete family information for a person.
     */
    public CompleteFamilyTreeResponse getCompleteFamilyTree(
            Long personId,
            int ancestorDepth,
            int descendantDepth) {

        // Validate and retrieve the selected person
        Person person = personRepository.findById(personId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Person not found with ID: " + personId
                ));

        // Selected person's summary
        PersonSummary personSummary = toSummary(person);

        // Retrieve ancestors
        AncestorTreeNode ancestors =
                ancestorService.getAncestors(personId, ancestorDepth);

        // Retrieve descendants and spouses
        FamilyTreeNode descendants =
                familyTreeService.getFamilyTree(
                        personId,
                        descendantDepth
                );

        // Retrieve siblings
        List<PersonSummary> siblings =
                familyTreeService.getSiblings(personId);

        return new CompleteFamilyTreeResponse(
                personSummary,
                ancestors,
                descendants,
                siblings
        );
    }

    private PersonSummary toSummary(Person person) {

        String displayName = person.getFirstName();

        if (person.getFather() != null) {
            displayName += " " + person.getFather().getFirstName();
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

