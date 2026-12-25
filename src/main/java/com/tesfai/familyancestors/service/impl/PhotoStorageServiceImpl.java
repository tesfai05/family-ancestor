package com.tesfai.familyancestors.service.impl;

import com.tesfai.familyancestors.service.PhotoStorageService;
import org.springframework.stereotype.Service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.io.IOException;
import java.nio.file.*;
import java.util.Iterator;
import java.util.UUID;

@Service
public class PhotoStorageServiceImpl implements PhotoStorageService {

    private final Path uploadDirectory;

    public PhotoStorageServiceImpl(
            @Value("${app.file-storage.profile-dir}") String directory) {

        this.uploadDirectory = Paths.get(directory)
                .toAbsolutePath()
                .normalize()
                .resolve("profiles");
    }

    @Override
    public String store(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please select a photograph.");
        }

        try {
            String extension = validateImage(file);

            Files.createDirectories(uploadDirectory);

            String filename = UUID.randomUUID() + extension;

            Path destination = uploadDirectory.resolve(filename)
                    .normalize();

            if (!destination.startsWith(uploadDirectory)) {
                throw new IllegalArgumentException("Invalid file path.");
            }

            Files.copy(
                    file.getInputStream(),
                    destination,
                    StandardCopyOption.REPLACE_EXISTING
            );

            return "profiles/" + filename;

        } catch (IOException ex) {
            throw new IllegalStateException(
                    "Unable to store the profile photograph.", ex
            );
        }
    }

    private String validateImage(MultipartFile file) throws IOException {

        try (ImageInputStream input =
                     ImageIO.createImageInputStream(file.getInputStream())) {

            if (input == null) {
                throw new IllegalArgumentException("Invalid image file.");
            }

            Iterator<ImageReader> readers =
                    ImageIO.getImageReaders(input);

            if (!readers.hasNext()) {
                throw new IllegalArgumentException(
                        "Only JPEG and PNG images are supported."
                );
            }

            ImageReader reader = readers.next();

            try {
                reader.setInput(input);

                String format = reader.getFormatName()
                        .toLowerCase();

                if (!format.equals("jpeg") && !format.equals("png")) {
                    throw new IllegalArgumentException(
                            "Only JPEG and PNG images are supported."
                    );
                }

                int width = reader.getWidth(0);
                int height = reader.getHeight(0);

                if (width <= 0 || height <= 0
                        || (long) width * height > 25_000_000L) {
                    throw new IllegalArgumentException(
                            "Image dimensions are too large."
                    );
                }

                return format.equals("jpeg") ? ".jpg" : ".png";

            } finally {
                reader.dispose();
            }
        }
    }

    public Path load(String relativePath) {

        Path file = uploadDirectory.getParent()
                .resolve(relativePath)
                .normalize();

        if (!file.startsWith(uploadDirectory.getParent())) {
            throw new IllegalArgumentException("Invalid photo path.");
        }

        return file;
    }

    @Override
    public void delete(String relativePath) {

        if (relativePath == null || relativePath.isBlank()) {
            return;
        }

        try {
            Files.deleteIfExists(load(relativePath));
        } catch (IOException ex) {
            throw new IllegalStateException(
                    "Unable to delete the old profile photograph.", ex
            );
        }
    }
}
