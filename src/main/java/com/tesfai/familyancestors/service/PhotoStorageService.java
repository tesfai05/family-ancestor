package com.tesfai.familyancestors.service;

import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;

public interface PhotoStorageService {
    String store(MultipartFile file);
    void delete(String relativePath);
    Path load(String relativePath);
}
