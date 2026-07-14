package com.sii.trainingtracker.service.impl;

import com.sii.trainingtracker.client.GoogleDriveService;
import com.sii.trainingtracker.dto.UploadedDocumentDto;
import com.sii.trainingtracker.exception.BadRequestException;
import com.sii.trainingtracker.exception.ResourceNotFoundException;
import com.sii.trainingtracker.exception.UnsupportedFileTypeException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.Resource;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DocumentUploadServiceImplTest {

    @TempDir
    Path tempDir;

    private DocumentUploadServiceImpl service;

    @BeforeEach
    void setUp() {
        GoogleDriveService disabledDrive = new GoogleDriveService() {
            @Override
            public boolean isEnabled() {
                return false;
            }

            @Override
            public UploadedDriveFile upload(String fileName, String contentType, java.io.InputStream content) {
                throw new UnsupportedOperationException("Drive is disabled in tests");
            }
        };
        service = new DocumentUploadServiceImpl(tempDir.toString(), disabledDrive);
    }

    @Test
    void upload_acceptsMarkdownFile() {
        MockMultipartFile file = new MockMultipartFile(
                "files", "policy.md", "text/markdown", "# Hello".getBytes());

        List<UploadedDocumentDto> result = service.upload(List.of(file), "admin", "ADMIN");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).filename()).isEqualTo("policy.md");
        assertThat(result.get(0).uploaderId()).isEqualTo("admin");
        assertThat(Files.exists(tempDir.resolve("policy.md"))).isTrue();
    }

    @Test
    void upload_acceptsDocxAndPdf() {
        MockMultipartFile docx = new MockMultipartFile("files", "guide.docx",
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document", "content".getBytes());
        MockMultipartFile pdf = new MockMultipartFile("files", "manual.pdf",
                "application/pdf", "content".getBytes());

        List<UploadedDocumentDto> result = service.upload(List.of(docx, pdf), "admin", "ADMIN");

        assertThat(result).extracting(UploadedDocumentDto::filename)
                .containsExactlyInAnyOrder("guide.docx", "manual.pdf");
    }

    @Test
    void upload_rejectsUnsupportedExtension() {
        MockMultipartFile file = new MockMultipartFile(
                "files", "notes.exe", "application/octet-stream", "hello".getBytes());

        assertThatThrownBy(() -> service.upload(List.of(file), "admin", "ADMIN"))
                .isInstanceOf(UnsupportedFileTypeException.class);
    }

    @Test
    void upload_acceptsPlainText() {
        MockMultipartFile file = new MockMultipartFile(
                "files", "notes.txt", "text/plain", "hello".getBytes());

        List<UploadedDocumentDto> result = service.upload(List.of(file), "admin", "ADMIN");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).filename()).isEqualTo("notes.txt");
    }

    @Test
    void upload_rejectsEmptyFile() {
        MockMultipartFile file = new MockMultipartFile(
                "files", "empty.md", "text/markdown", new byte[0]);

        assertThatThrownBy(() -> service.upload(List.of(file), "admin", "ADMIN"))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void upload_rejectsOversizedFile() {
        byte[] tooLarge = new byte[21 * 1024 * 1024];
        MockMultipartFile file = new MockMultipartFile(
                "files", "huge.md", "text/markdown", tooLarge);

        assertThatThrownBy(() -> service.upload(List.of(file), "admin", "ADMIN"))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void upload_stripsPathTraversalSegmentsFromFilename() {
        MockMultipartFile file = new MockMultipartFile(
                "files", "../../evil.md", "text/markdown", "bad".getBytes());

        List<UploadedDocumentDto> result = service.upload(List.of(file), "admin", "ADMIN");

        // the malicious path segments must be stripped, and the file written only
        // inside the configured upload directory - never above it
        assertThat(result.get(0).filename()).isEqualTo("evil.md");
        assertThat(Files.exists(tempDir.resolve("evil.md"))).isTrue();
        assertThat(Files.exists(tempDir.getParent().resolve("evil.md"))).isFalse();
    }

    @Test
    void list_returnsFilesWithoutUploaderInfo() {
        MockMultipartFile file = new MockMultipartFile(
                "files", "policy.md", "text/markdown", "# Hello".getBytes());
        service.upload(List.of(file), "admin", "ADMIN");

        List<UploadedDocumentDto> listed = service.list();

        assertThat(listed).hasSize(1);
        assertThat(listed.get(0).filename()).isEqualTo("policy.md");
        assertThat(listed.get(0).uploaderId()).isNull();
        assertThat(listed.get(0).uploaderRole()).isNull();
    }

    @Test
    void list_emptyDirectoryReturnsEmptyList() {
        assertThat(service.list()).isEmpty();
    }

    @Test
    void delete_removesFileFromUploadDirectory() {
        MockMultipartFile file = new MockMultipartFile(
                "files", "policy.md", "text/markdown", "# Hello".getBytes());
        service.upload(List.of(file), "admin", "ADMIN");
        assertThat(Files.exists(tempDir.resolve("policy.md"))).isTrue();

        service.delete("policy.md");

        assertThat(Files.exists(tempDir.resolve("policy.md"))).isFalse();
        assertThat(service.list()).isEmpty();
    }

    @Test
    void delete_missingFileThrowsResourceNotFound() {
        assertThatThrownBy(() -> service.delete("missing.md"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void delete_rejectsPathTraversalAttempt() {
        assertThatThrownBy(() -> service.delete("../outside.md"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void loadAsResource_returnsReadableContentForExistingFile() throws IOException {
        MockMultipartFile file = new MockMultipartFile(
                "files", "policy.md", "text/markdown", "# Hello".getBytes());
        service.upload(List.of(file), "admin", "ADMIN");

        Resource resource = service.loadAsResource("policy.md");

        assertThat(resource.exists()).isTrue();
        try (var input = resource.getInputStream()) {
            assertThat(input.readAllBytes()).isEqualTo("# Hello".getBytes());
        }
    }

    @Test
    void loadAsResource_missingFileThrowsResourceNotFound() {
        assertThatThrownBy(() -> service.loadAsResource("missing.md"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void loadAsResource_rejectsPathTraversalAttempt() {
        assertThatThrownBy(() -> service.loadAsResource("../outside.md"))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
