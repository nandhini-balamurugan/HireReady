package com.hireready.service.impl;

import com.hireready.common.exception.BadRequestException;
import com.hireready.common.exception.ResourceNotFoundException;
import com.hireready.service.FileStorageService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.UUID;

/**
 * Stores validated PDF resumes on local disk using UUID filenames and path-traversal protection.
 */
@Service
public class LocalFileStorageService implements FileStorageService {

    private static final byte[] PDF_MAGIC_BYTES = "%PDF-".getBytes(StandardCharsets.US_ASCII);

    private final Path uploadDir;
    private final long maxSizeBytes;

    public LocalFileStorageService(
            @Value("${app.storage.resume-upload-dir:./uploads/resumes}") String uploadDirRaw,
            @Value("${app.storage.max-resume-size-bytes:5242880}") long maxSizeBytes) {
        this.uploadDir = Paths.get(uploadDirRaw).toAbsolutePath().normalize();
        this.maxSizeBytes = maxSizeBytes;
        try {
            Files.createDirectories(this.uploadDir);
        } catch (IOException ex) {
            throw new IllegalStateException("Could not initialize resume upload directory", ex);
        }
    }

    @Override
    public StoredFile storeResumePdf(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Resume file must not be empty");
        }
        if (file.getSize() > maxSizeBytes) {
            throw new BadRequestException("Resume file exceeds maximum allowed size of " + (maxSizeBytes / (1024 * 1024)) + " MB");
        }

        String originalName = StringUtils.cleanPath(file.getOriginalFilename() == null ? "resume.pdf" : file.getOriginalFilename());
        if (!originalName.toLowerCase().endsWith(".pdf")) {
            throw new BadRequestException("Only PDF resume files (.pdf) are allowed");
        }

        // Verify actual %PDF- file signature (prevents renamed executables/text files)
        try (InputStream is = file.getInputStream()) {
            byte[] header = new byte[PDF_MAGIC_BYTES.length];
            int read = is.read(header);
            if (read < PDF_MAGIC_BYTES.length || !startsWithMagic(header)) {
                throw new BadRequestException("Invalid PDF file content. Please upload a valid PDF document.");
            }
        } catch (IOException ex) {
            throw new BadRequestException("Could not read uploaded resume file");
        }

        String storedFilename = UUID.randomUUID() + ".pdf";
        Path targetLocation = uploadDir.resolve(storedFilename).normalize();
        if (!targetLocation.startsWith(uploadDir)) {
            throw new BadRequestException("Invalid file path");
        }

        try (InputStream in = file.getInputStream()) {
            Files.copy(in, targetLocation, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to store resume file", ex);
        }

        return new StoredFile(originalName, storedFilename, targetLocation.toString(), file.getSize());
    }

    @Override
    public Resource loadFileAsResource(String storagePath) {
        try {
            Path resolved = Paths.get(storagePath).toAbsolutePath().normalize();
            if (!resolved.startsWith(uploadDir)) {
                throw new BadRequestException("Access to file path is not allowed");
            }
            Resource resource = new UrlResource(resolved.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new ResourceNotFoundException("Resume file not found on storage");
            }
            return resource;
        } catch (MalformedURLException ex) {
            throw new ResourceNotFoundException("Resume file path is invalid");
        }
    }

    private boolean startsWithMagic(byte[] header) {
        for (int i = 0; i < PDF_MAGIC_BYTES.length; i++) {
            if (header[i] != PDF_MAGIC_BYTES[i]) {
                return false;
            }
        }
        return true;
    }
}
