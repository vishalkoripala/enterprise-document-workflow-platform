package com.enterprise.workflow.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
@Profile({"local", "default"})
public class LocalStorageService implements StorageService {

    @Value("${app.upload.dir}")
    private String uploadDir;

    @Override
    public String storeFile(MultipartFile file, String uniqueName) throws IOException {
        File uploadFolder = new File(uploadDir);
        if (!uploadFolder.exists()) {
            uploadFolder.mkdirs();
        }
        Path filePath = Paths.get(uploadDir, uniqueName);
        Files.copy(file.getInputStream(), filePath);
        return filePath.toString();
    }

    @Override
    public byte[] loadFile(String key) throws IOException {
        Path path = Paths.get(key);
        return Files.readAllBytes(path);
    }

    @Override
    public void deleteFile(String key) {
        try {
            Path path = Paths.get(key);
            Files.deleteIfExists(path);
        } catch (IOException e) {
            System.err.println("Error deleting local file: " + e.getMessage());
        }
    }

    @Override
    public String generateDownloadUrl(String key) {
        return key;
    }
}
