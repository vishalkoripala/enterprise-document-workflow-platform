package com.enterprise.workflow.service;

import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;

public interface StorageService {
    String storeFile(MultipartFile file, String uniqueName) throws IOException;
    byte[] loadFile(String key) throws IOException;
    void deleteFile(String key);
    String generateDownloadUrl(String key);
}
