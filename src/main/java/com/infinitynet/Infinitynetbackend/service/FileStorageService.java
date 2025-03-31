package com.infinitynet.Infinitynetbackend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

@Service
public class FileStorageService {
    @Value("${upload.dir}") // Load upload folder from properties
    private String uploadDir;

    public String saveFile(MultipartFile file, String userId) throws IOException {
        // Create folder if it doesn't exist
        File directory = new File(uploadDir);
        if (!directory.exists()) {
            directory.mkdirs();
        }

        // Define file name: userId + original filename
        String fileName = userId + "_" + file.getOriginalFilename();
        Path filePath = Path.of(uploadDir, fileName);

        // Save file to the folder
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        // Return file path
        return filePath.toString();
    }
    public void deleteFile(String filePath) {
        File file = new File(filePath);
        if (file.exists()) {
            file.delete(); // Delete the file if it exists
        }
    }
}
