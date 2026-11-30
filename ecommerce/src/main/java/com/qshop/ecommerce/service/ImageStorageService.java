package com.qshop.ecommerce.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;

@Service
public class ImageStorageService {

    @Value("${app.upload.dir}")
    private String uploadDir;

    public String storeImage(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(
                    "Product image is required");
        }

        String contentType = file.getContentType();

        String extension = switch (
                contentType == null ? "" : contentType) {

            case "image/jpeg" -> ".jpg";
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";

            default -> throw new IllegalArgumentException(
                    "Only JPG, PNG and WebP images are allowed");
        };

        try {
            Path directory = Paths.get(uploadDir)
                    .toAbsolutePath()
                    .normalize();

            Files.createDirectories(directory);

            String filename = UUID.randomUUID() + extension;

            Path destination = directory.resolve(filename);

            Files.copy(
                    file.getInputStream(),
                    destination,
                    StandardCopyOption.REPLACE_EXISTING
            );

            return "/uploads/products/" + filename;

        } catch (IOException ex) {
            throw new RuntimeException(
                    "Unable to store product image", ex);
        }
    }

    public void deleteImage(String imageUrl) {

        if (imageUrl == null ||
                !imageUrl.startsWith("/uploads/products/")) {
            return;
        }

        try {
            Path directory = Paths.get(uploadDir)
                    .toAbsolutePath()
                    .normalize();

            String filename = imageUrl.substring(
                    "/uploads/products/".length());

            Path file = directory.resolve(filename).normalize();

            if (file.startsWith(directory)) {
                Files.deleteIfExists(file);
            }

        } catch (IOException ex) {
            throw new RuntimeException(
                    "Unable to delete product image", ex);
        }
    }
}
