package com.sii.trainingtracker.controller;

import com.sii.trainingtracker.dto.UploadedDocumentDto;
import com.sii.trainingtracker.service.DocumentUploadService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.util.List;

@RestController
@RequestMapping("/api/admin/documents")
public class DocumentUploadController {

    private final DocumentUploadService documentUploadService;

    public DocumentUploadController(DocumentUploadService documentUploadService) {
        this.documentUploadService = documentUploadService;
    }

    @PostMapping("/upload")
    public List<UploadedDocumentDto> upload(@RequestParam("files") List<MultipartFile> files,
                                             @RequestParam String uploaderId,
                                             @RequestParam String uploaderRole) {
        return documentUploadService.upload(files, uploaderId, uploaderRole);
    }

    @GetMapping
    public List<UploadedDocumentDto> list() {
        return documentUploadService.list();
    }

    @DeleteMapping("/{filename}")
    public void delete(@PathVariable String filename) {
        documentUploadService.delete(filename);
    }

    @GetMapping("/{filename}/content")
    public ResponseEntity<Resource> content(@PathVariable String filename) throws IOException {
        Resource resource = documentUploadService.loadAsResource(filename);
        String contentType = Files.probeContentType(resource.getFile().toPath());

        return ResponseEntity.ok()
                .contentType(contentType != null ? MediaType.parseMediaType(contentType) : MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }
}
