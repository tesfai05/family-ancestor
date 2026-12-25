package com.tesfai.familyancestors.service.impl;


import com.tesfai.familyancestors.entity.Person;
import com.tesfai.familyancestors.repository.PersonRepository;
import com.tesfai.familyancestors.service.PhotoStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import jakarta.persistence.EntityNotFoundException;
import java.io.IOException;
import java.nio.file.Path;

@Service
@RequiredArgsConstructor
public class ProfilePhotoService {

    private final PersonRepository personRepository;
    private final PhotoStorageService photoStorageService;

    /**
     * Uploads or replaces a person's profile photo.
     */
    @Transactional
    public String uploadPhoto(Long personId, MultipartFile file) {

        Person person = getPerson(personId);

        // Save the new photo to disk
        String newPhotoPath = photoStorageService.store(file);

        String oldPhotoPath = person.getProfilePhoto();

        try {
            // Update the database with the new photo path
            person.setProfilePhoto(newPhotoPath);
            personRepository.save(person);

            // Delete the old photo only after the database transaction commits
            if (oldPhotoPath != null && !oldPhotoPath.isBlank()) {
                deleteAfterCommit(oldPhotoPath);
            }

            // If the transaction rolls back, delete the newly uploaded file
            deleteNewPhotoAfterRollback(newPhotoPath);

            return "/api/persons/" + personId + "/photo";

        } catch (RuntimeException exception) {
            // If an error occurs before transaction completion,
            // clean up the newly uploaded file.
            photoStorageService.delete(newPhotoPath);
            throw exception;
        }
    }

    /**
     * Retrieves a person's profile photo.
     */
    @Transactional(readOnly = true)
    public Resource getPhoto(Long personId) throws IOException {

        Person person = getPerson(personId);

        String photoPath = person.getProfilePhoto();

        if (photoPath == null || photoPath.isBlank()) {
            throw new EntityNotFoundException(
                    "Profile photo not found for person ID: " + personId
            );
        }

        Path filePath = photoStorageService.load(photoPath);
        Resource resource = new UrlResource(filePath.toUri());

        if (!resource.exists() || !resource.isReadable()) {
            throw new IOException("Could not read profile photo: " + photoPath);
        }
        return resource;
    }

    /**
     * Determines the content type of a person's profile photo.
     */
    @Transactional(readOnly = true)
    public MediaType getPhotoMediaType(Long personId) {

        Person person = getPerson(personId);

        String photoPath = person.getProfilePhoto();

        if (photoPath == null || photoPath.isBlank()) {
            throw new EntityNotFoundException(
                    "Profile photo not found for person ID: " + personId
            );
        }

        String extension = getFileExtension(photoPath);

        if ("png".equalsIgnoreCase(extension)) {
            return MediaType.IMAGE_PNG;
        }

        if ("jpg".equalsIgnoreCase(extension)
                || "jpeg".equalsIgnoreCase(extension)) {
            return MediaType.IMAGE_JPEG;
        }

        throw new IllegalArgumentException(
                "Unsupported profile photo format."
        );
    }

    /**
     * Removes a person's profile photo.
     */
    @Transactional
    public void deletePhoto(Long personId) {

        Person person = getPerson(personId);

        String oldPhotoPath = person.getProfilePhoto();

        if (oldPhotoPath == null || oldPhotoPath.isBlank()) {
            return;
        }

        person.setProfilePhoto(null);
        personRepository.save(person);

        // Delete the physical file only after the DB transaction commits
        deleteAfterCommit(oldPhotoPath);
    }

    private Person getPerson(Long personId) {
        return personRepository.findById(personId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Person not found with ID: " + personId
                ));
    }

    private String getFileExtension(String filePath) {

        int lastDot = filePath.lastIndexOf('.');

        if (lastDot < 0 || lastDot == filePath.length() - 1) {
            return "";
        }

        return filePath.substring(lastDot + 1);
    }

    private void deleteAfterCommit(String filePath) {

        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            throw new IllegalStateException(
                    "No active transaction synchronization."
            );
        }

        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {

                    @Override
                    public void afterCommit() {
                        photoStorageService.delete(filePath);
                    }
                }
        );
    }

    private void deleteNewPhotoAfterRollback(String filePath) {

        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            throw new IllegalStateException(
                    "No active transaction synchronization."
            );
        }

        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {

                    @Override
                    public void afterCompletion(int status) {

                        if (status != STATUS_COMMITTED) {
                            photoStorageService.delete(filePath);
                        }
                    }
                }
        );
    }
}

