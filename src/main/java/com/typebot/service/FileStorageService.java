package com.typebot.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Slf4j
@Service
public class FileStorageService {

    @Value("${file.upload-dir:uploads}")
    private String uploadDir;

    @Value("${file.base-url:http://localhost:8080}")
    private String baseUrl;

    /**
     * Store file and return accessible URL
     */
    public String storeFile(MultipartFile file, Long chatbotId, String blockType) {
        try {
            // Create directory structure: uploads/chatbot_{id}/{blockType}/
            Path uploadPath = Paths.get(uploadDir, "chatbot_" + chatbotId, blockType.toLowerCase());
            Files.createDirectories(uploadPath);

            // Generate unique filename
            String originalFilename = StringUtils.cleanPath(file.getOriginalFilename());
            String fileExtension = getFileExtension(originalFilename);
            String uniqueFilename = UUID.randomUUID().toString() + fileExtension;

            // Copy file to target location
            Path targetLocation = uploadPath.resolve(uniqueFilename);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

            // Return accessible URL
            String fileUrl = String.format("%s/files/chatbot_%d/%s/%s", 
                    baseUrl, chatbotId, blockType.toLowerCase(), uniqueFilename);
            
            log.info("File stored successfully at: {}", targetLocation);
            return fileUrl;

        } catch (IOException e) {
            log.error("Failed to store file", e);
            throw new RuntimeException("Could not store file. Please try again!", e);
        }
    }

    /**
     * Delete file from storage
     */
    public void deleteFile(String fileUrl) {
        try {
            // Extract file path from URL
            String filePath = fileUrl.replace(baseUrl + "/files/", "");
            Path targetPath = Paths.get(uploadDir, filePath);

            Files.deleteIfExists(targetPath);
            log.info("File deleted: {}", targetPath);

        } catch (IOException e) {
            log.error("Failed to delete file: {}", fileUrl, e);
            throw new RuntimeException("Could not delete file", e);
        }
    }

    /**
     * Validate file size
     */
    public void validateFileSize(MultipartFile file, long maxSizeInMB) {
        long maxSizeInBytes = maxSizeInMB * 1024 * 1024;
        if (file.getSize() > maxSizeInBytes) {
            throw new IllegalArgumentException(
                    String.format("File size exceeds maximum limit of %d MB", maxSizeInMB));
        }
    }

    private String getFileExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf("."));
    }
}