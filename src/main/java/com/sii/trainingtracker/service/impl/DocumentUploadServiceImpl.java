package com.sii.trainingtracker.service.impl;

import com.sii.trainingtracker.dto.UploadedDocumentDto;
import com.sii.trainingtracker.exception.BadRequestException;
import com.sii.trainingtracker.exception.ResourceNotFoundException;
import com.sii.trainingtracker.exception.UnsupportedFileTypeException;
import com.sii.trainingtracker.service.DocumentUploadService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.net.MalformedURLException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

@Service
public class DocumentUploadServiceImpl implements DocumentUploadService {

    private static final Logger log = LoggerFactory.getLogger(DocumentUploadServiceImpl.class);

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(".md", ".docx", ".pdf");
    private static final long MAX_FILE_SIZE_BYTES = 20L * 1024 * 1024;

    private final Path uploadDir;

    public DocumentUploadServiceImpl(@Value("${upload.docs-path}") String uploadDocsPath) {
        this.uploadDir = Path.of(uploadDocsPath);
        try {
            Files.createDirectories(uploadDir);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to create upload directory: " + uploadDir, e);
        }
    }

    @Override
    public List<UploadedDocumentDto> upload(List<MultipartFile> files, String uploaderId, String uploaderRole) {
        return files.stream().map(file -> storeOne(file, uploaderId, uploaderRole)).toList();
    }

    private UploadedDocumentDto storeOne(MultipartFile file, String uploaderId, String uploaderRole) {
        if (file.isEmpty()) {
            throw new BadRequestException("Uploaded file is empty: " + file.getOriginalFilename());
        }
        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new BadRequestException("File exceeds maximum allowed size of 20MB: " + file.getOriginalFilename());
        }

        String safeFilename = sanitizeFilename(file.getOriginalFilename());
        String extension = extensionOf(safeFilename);
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new UnsupportedFileTypeException(
                    "Unsupported file type: " + safeFilename + " (allowed: .md, .docx, .pdf)");
        }

        Path target = uploadDir.resolve(safeFilename).normalize();
        if (!target.startsWith(uploadDir)) {
            throw new BadRequestException("Invalid filename: " + file.getOriginalFilename());
        }

        try {
            file.transferTo(target);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to store uploaded file: " + safeFilename, e);
        }

        log.info("Stored uploaded document: filename={}, uploaderId={}, uploaderRole={}, sizeBytes={}",
                safeFilename, uploaderId, uploaderRole, file.getSize());

        return new UploadedDocumentDto(safeFilename, file.getContentType(), file.getSize(),
                uploaderId, uploaderRole, Instant.now());
    }

    @Override
    public List<UploadedDocumentDto> list() {
        try (Stream<Path> paths = Files.list(uploadDir)) {
            return paths.filter(Files::isRegularFile)
                    .map(this::toDto)
                    .toList();
        } catch (IOException e) {
            throw new IllegalStateException("Failed to list upload directory: " + uploadDir, e);
        }
    }

    private UploadedDocumentDto toDto(Path path) {
        try {
            long sizeBytes = Files.size(path);
            FileTime lastModified = Files.getLastModifiedTime(path);
            String contentType = Files.probeContentType(path);
            return new UploadedDocumentDto(
                    path.getFileName().toString(), contentType, sizeBytes, null, null, lastModified.toInstant());
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read file metadata: " + path, e);
        }
    }

    @Override
    public void delete(String filename) {
        String safeFilename = sanitizeFilename(filename);
        Path target = uploadDir.resolve(safeFilename).normalize();
        if (!target.startsWith(uploadDir)) {
            throw new BadRequestException("Invalid filename: " + filename);
        }
        if (!Files.isRegularFile(target)) {
            throw new ResourceNotFoundException("Uploaded document", safeFilename);
        }

        try {
            Files.delete(target);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to delete uploaded file: " + safeFilename, e);
        }

        log.info("Deleted uploaded document: filename={}", safeFilename);
    }

    @Override
    public Resource loadAsResource(String filename) {
        String safeFilename = sanitizeFilename(filename);
        Path target = uploadDir.resolve(safeFilename).normalize();
        if (!target.startsWith(uploadDir)) {
            throw new BadRequestException("Invalid filename: " + filename);
        }
        if (!Files.isRegularFile(target)) {
            throw new ResourceNotFoundException("Uploaded document", safeFilename);
        }

        try {
            return new UrlResource(target.toUri());
        } catch (MalformedURLException e) {
            throw new IllegalStateException("Failed to load uploaded file: " + safeFilename, e);
        }
    }

    private String sanitizeFilename(String originalFilename) {
        if (originalFilename == null || originalFilename.isBlank()) {
            throw new BadRequestException("Uploaded file has no filename");
        }
        String name = Path.of(originalFilename).getFileName().toString();
        if (name.equals(".") || name.equals("..") || name.isBlank()) {
            throw new BadRequestException("Invalid filename: " + originalFilename);
        }
        return name;
    }

    private String extensionOf(String filename) {
        int dotIndex = filename.lastIndexOf('.');
        return dotIndex >= 0 ? filename.substring(dotIndex).toLowerCase() : "";
    }
}
