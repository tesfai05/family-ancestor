package com.tesfai.familyancestors.controller;

import com.tesfai.familyancestors.dto.*;
import com.tesfai.familyancestors.service.PersonService;
import com.tesfai.familyancestors.service.impl.AncestorService;
import com.tesfai.familyancestors.service.impl.CombinedFamilyTreeService;
import com.tesfai.familyancestors.service.impl.FamilyTreeService;
import com.tesfai.familyancestors.service.impl.ProfilePhotoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/persons")
@RequiredArgsConstructor
public class PersonController {
    private final PersonService personService;
    private final ProfilePhotoService profilePhotoService;
    private final FamilyTreeService familyTreeService;
    private final AncestorService ancestorService;
    private final CombinedFamilyTreeService combinedFamilyTreeService;
    @GetMapping
    public ResponseEntity<List<PersonResponse>> getAllPersonProfile(){
        return ResponseEntity.ok(personService.getAllPersonProfile());
    }
    @PostMapping
    public ResponseEntity<PersonResponse> addPerson(@Valid @RequestBody PersonRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(personService.createPerson(request));
    }
    @GetMapping("/{id}")
    public ResponseEntity<PersonResponse> getPersonProfile(@PathVariable("id") Long id){
        return ResponseEntity.ok(personService.getPersonById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PersonResponse> updatePersonProfile(@PathVariable("id")  Long id, @Valid @RequestBody PersonRequest request){
        return ResponseEntity.ok(personService.updatePerson(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<PersonResponse> deletePerson(@PathVariable("id")  Long id){
        personService.deletePerson(id);
        return ResponseEntity.noContent().build();
    }
    @GetMapping("/search")
    public ResponseEntity<List<PersonResponse>> searchPerson(@RequestParam("query") String query){
        return ResponseEntity.ok(personService.searchPersons(query));
    }
    @GetMapping("/{id}/children")
    public ResponseEntity<List<PersonResponse>> getChildren(@PathVariable("id") Long id){
        return ResponseEntity.ok(personService.getChildren(id));
    }


    @PostMapping("/{id}/spouses/{spouseId}")
    public ResponseEntity<Void> addSpouse(
            @PathVariable Long id,
            @PathVariable Long spouseId) {

        personService.addSpouse(id, spouseId);

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}/spouses/{spouseId}")
    public ResponseEntity<Void> removeSpouse(
            @PathVariable Long id,
            @PathVariable Long spouseId) {

        personService.removeSpouse(id, spouseId);

        return ResponseEntity.noContent().build();
    }

    @PostMapping(
            value = "/{id}/photo",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<Map<String, String>> uploadPhoto(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) {

        String photoUrl = profilePhotoService.uploadPhoto(id, file);

        return ResponseEntity.ok(
                Map.of("photoUrl", photoUrl)
        );
    }
    @GetMapping("/{id}/photo")
    public ResponseEntity<Resource> getPhoto(
            @PathVariable Long id) throws IOException {

        Resource photo = profilePhotoService.getPhoto(id);

        MediaType mediaType = profilePhotoService.getPhotoMediaType(id);

        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "inline"
                )
                .body(photo);
    }

    @DeleteMapping("/{id}/photo")
    public ResponseEntity<Void> deletePhoto(@PathVariable Long id) {

        profilePhotoService.deletePhoto(id);

        return ResponseEntity.noContent().build();
    }


    @GetMapping("/{id}/family-tree")
    public ResponseEntity<FamilyTreeNode> getFamilyTree(
            @PathVariable Long id,
            @RequestParam(defaultValue = "3") int depth) {

        return ResponseEntity.ok(
                familyTreeService.getFamilyTree(id, depth)
        );
    }

    @GetMapping("/{id}/siblings")
    public ResponseEntity<List<PersonSummary>> getSiblings(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                familyTreeService.getSiblings(id)
        );
    }


    @GetMapping("/{id}/ancestors")
    public ResponseEntity<AncestorTreeNode> getAncestors(
            @PathVariable Long id,
            @RequestParam(defaultValue = "4") int depth) {

        return ResponseEntity.ok(
                ancestorService.getAncestors(id, depth)
        );
    }


    @GetMapping("/{id}/complete-family-tree")
    public ResponseEntity<CompleteFamilyTreeResponse> getCompleteFamilyTree(
            @PathVariable Long id,
            @RequestParam(defaultValue = "4") int ancestorDepth,
            @RequestParam(defaultValue = "3") int descendantDepth) {

        return ResponseEntity.ok(
                combinedFamilyTreeService.getCompleteFamilyTree(
                        id,
                        ancestorDepth,
                        descendantDepth
                )
        );
    }
}
