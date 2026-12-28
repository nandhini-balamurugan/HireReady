package com.hireready.service;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {
    record StoredFile(String originalFilename, String storedFilename, String storagePath, long sizeBytes) {}

    StoredFile storeResumePdf(MultipartFile file);
    Resource loadFileAsResource(String storagePath);
}
