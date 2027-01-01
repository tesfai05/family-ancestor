package com.tesfai.familyancestors.service.impl;

import com.tesfai.familyancestors.dto.PersonRequest;
import com.tesfai.familyancestors.dto.PersonResponse;
import com.tesfai.familyancestors.dto.PersonSummaryResponse;
import com.tesfai.familyancestors.entity.Person;
import com.tesfai.familyancestors.repository.PersonRepository;
import com.tesfai.familyancestors.service.PersonService;

import jakarta.persistence.EntityNotFoundException;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class PersonServiceImpl implements PersonService {
    private final PersonRepository personRepository;

    @Override
    public PersonResponse createPerson(PersonRequest request) {

        validateRequest(request, null);

        Person person = new Person();

        updatePersonFields(person, request);

        return mapToResponse(personRepository.save(person));
    }

    @Override
    @Transactional(readOnly = true)
    public PersonResponse getPersonById(Long id) {

        Person person = getPerson(id);

        return mapToResponse(person);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PersonResponse> getAllPersons() {

        return personRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PersonResponse> searchPersons(String query) {

        if (!StringUtils.hasText(query)) {
            return List.of();
        }

        return personRepository.searchPersons(query.trim())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PersonResponse> getChildren(Long personId) {
        getPerson(personId); // Ensure parent exists
        return personRepository.findChildrenByParentId(personId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public PersonResponse updatePerson(Long id, PersonRequest request) {

        Person person = getPerson(id);

        validateRequest(request, id);

        updatePersonFields(person, request);

        return mapToResponse(personRepository.save(person));
    }

    @Override
    public void deletePerson(Long id) {

        Person person = getPerson(id);

        boolean hasChildren =
                !personRepository.findByFather_Id(id).isEmpty()
                        || !personRepository.findByMother_Id(id).isEmpty();

        if (hasChildren
                || person.getFather() != null
                || person.getMother() != null
                || !person.getSpouses().isEmpty()) {

            throw new IllegalStateException(
                    "Cannot delete a person with existing family relationships."
            );
        }

        personRepository.delete(person);
    }

    private Person getPerson(Long id) {

        return personRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Person not found with ID: " + id
                        )
                );
    }

    private void validateRequest(PersonRequest request, Long personId) {

        if (request == null || !StringUtils.hasText(request.firstName())) {
            throw new IllegalArgumentException("First name is required.");
        }


        if (request.fatherId() != null
                && request.fatherId().equals(request.motherId())) {
            throw new IllegalArgumentException(
                    "Father and mother cannot be the same person."
            );
        }

        if (personId != null) {

            if (personId.equals(request.fatherId())
                    || personId.equals(request.motherId())) {
                throw new IllegalArgumentException(
                        "A person cannot be their own parent."
                );
            }

            validateNoCircularAncestry(personId, request.fatherId());
            validateNoCircularAncestry(personId, request.motherId());
        }

        if (request.fatherId() != null) {
            getPerson(request.fatherId());
        }

        if (request.motherId() != null) {
            getPerson(request.motherId());
        }
    }

    private void updatePersonFields(
            Person person,
            PersonRequest request) {

        person.setFirstName(request.firstName().trim());
        person.setGender(request.gender());
        person.setBiography(request.biography());
        //person.setProfilePhoto(request.profilePhoto());

        person.setFather(
                request.fatherId() == null
                        ? null
                        : getPerson(request.fatherId())
        );

        person.setMother(
                request.motherId() == null
                        ? null
                        : getPerson(request.motherId())
        );
    }

    private PersonResponse mapToResponse(Person person) {

        String fatherName = person.getFather() != null
                ? person.getFather().getFirstName()
                : null;

        String motherName = person.getMother() != null
                ? person.getMother().getFirstName()
                : null;

        Set<PersonSummaryResponse> spouses = person.getSpouses()
                .stream()
                .map(this::mapToSummaryResponse)
                .collect(Collectors.toSet());

        Set<PersonSummaryResponse> children  = personRepository.findChildrenByParentId(person.getId())
                .stream()
                .map(this::mapToSummaryResponse)
                .collect(Collectors.toSet());

        Set<PersonSummaryResponse> siblings = personRepository.findSiblings(person.getId())
                .stream()
                .map(this::mapToSummaryResponse)
                .collect(Collectors.toSet());

        String displayName = person.getFirstName()
                + (fatherName != null ? " " + fatherName : "");
        String photoUrl = person.getProfilePhoto() != null
                ? "/api/persons/" + person.getId() + "/photo"
                : null;
        return new PersonResponse(
                person.getId(),
                person.getFirstName(),
                person.getGender(),
                person.getFather() != null
                        ? person.getFather().getId() : null,
                fatherName,
                person.getMother() != null
                        ? person.getMother().getId() : null,
                motherName,
                spouses,
                children,
                siblings,
                displayName,
                person.getBiography(),
                photoUrl,
                person.getCreatedAt(),
                person.getUpdatedAt()
        );
    }

    private PersonSummaryResponse mapToSummaryResponse(Person person) {
        String fatherName = person.getFather() != null
                ? person.getFather().getFirstName()
                : null;
        String displayName = person.getFirstName()
                + (fatherName != null ? " " + fatherName : "");
        String photoUrl = person.getProfilePhoto() != null
                ? "/api/persons/" + person.getId() + "/photo"
                : null;

        return new PersonSummaryResponse(
                person.getId(),
                person.getFirstName(),
                displayName,
                photoUrl
        );
    }

    @Override
    public void addSpouse(Long personId, Long spouseId) {

        if (personId.equals(spouseId)) {
            throw new IllegalArgumentException(
                    "A person cannot be their own spouse."
            );
        }

        Person person = getPerson(personId);
        Person spouse = getPerson(spouseId);

        person.getSpouses().add(spouse);
        spouse.getSpouses().add(person);

        personRepository.save(person);
        personRepository.save(spouse);
    }
    @Override
    public void removeSpouse(Long personId, Long spouseId) {

        Person person = getPerson(personId);
        Person spouse = getPerson(spouseId);

        person.getSpouses().remove(spouse);
        spouse.getSpouses().remove(person);

        personRepository.save(person);
        personRepository.save(spouse);
    }

    @Override
    public List<PersonResponse> getAllPersonProfile() {
        List<Person> personList = personRepository.findAll();
        return personList.stream()
                .map(this::mapToResponse)
                .toList();
    }

    private void validateNoCircularAncestry(
            Long personId,
            Long proposedParentId) {

        if (personId == null || proposedParentId == null) {
            return;
        }

        java.util.Set<Long> visited = new java.util.HashSet<>();
        java.util.Deque<Person> ancestors = new java.util.ArrayDeque<>();

        ancestors.push(getPerson(proposedParentId));

        while (!ancestors.isEmpty()) {

            Person current = ancestors.pop();

            if (!visited.add(current.getId())) {
                continue;
            }

            if (current.getId().equals(personId)) {
                throw new IllegalArgumentException(
                        "Invalid family relationship: circular ancestry detected."
                );
            }

            if (current.getFather() != null) {
                ancestors.push(current.getFather());
            }

            if (current.getMother() != null) {
                ancestors.push(current.getMother());
            }
        }
    }

}
