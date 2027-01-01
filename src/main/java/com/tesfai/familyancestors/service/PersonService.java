package com.tesfai.familyancestors.service;

import com.tesfai.familyancestors.dto.PersonRequest;
import com.tesfai.familyancestors.dto.PersonResponse;

import java.util.List;

public interface PersonService {
    PersonResponse createPerson(PersonRequest request);

    PersonResponse getPersonById(Long id);

    List<PersonResponse> getAllPersons();

    List<PersonResponse> searchPersons(String query);

    List<PersonResponse> getChildren(Long personId);

    PersonResponse updatePerson(Long id, PersonRequest request);

    void deletePerson(Long id);


    void addSpouse(Long personId, Long spouseId);

    void removeSpouse(Long personId, Long spouseId);

    List<PersonResponse> getAllPersonProfile();
}
