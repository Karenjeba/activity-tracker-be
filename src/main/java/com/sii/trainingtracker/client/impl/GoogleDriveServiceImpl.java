package com.sii.trainingtracker.client.impl;

import com.google.api.client.auth.oauth2.Credential;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.InputStreamContent;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.model.File;
import com.google.api.services.drive.model.FileList;
import com.google.api.services.drive.model.Permission;
import com.sii.trainingtracker.client.GoogleDriveService;
import com.sii.trainingtracker.model.DriveDocumentLink;
import com.sii.trainingtracker.repository.DriveDocumentLinkRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;

@Service
public class GoogleDriveServiceImpl implements GoogleDriveService {

    private static final Logger log = LoggerFactory.getLogger(GoogleDriveServiceImpl.class);

    private final DriveDocumentLinkRepository driveDocumentLinkRepository;
    private final String folderId;
    private final Drive drive;

    public GoogleDriveServiceImpl(
            DriveDocumentLinkRepository driveDocumentLinkRepository,
            @Value("${google-drive.enabled:true}") boolean configuredEnabled,
            @Value("${google-drive.oauth-client-path}") String oauthClientPath,
            @Value("${google-drive.token-store-path}") String tokenStorePath,
            @Value("${google-drive.folder-id:}") String folderId
    ) {
        this.driveDocumentLinkRepository = driveDocumentLinkRepository;
        this.folderId = folderId;
        this.drive = configuredEnabled ? buildClient(oauthClientPath, tokenStorePath) : null;
    }

    private Drive buildClient(String oauthClientPath, String tokenStorePath) {
        if (!Files.isRegularFile(Path.of(oauthClientPath))) {
            log.warn("Google Drive integration disabled: OAuth client file not found at {}", oauthClientPath);
            return null;
        }
        try {
            Credential credential = GoogleDriveOAuth.loadCredential(oauthClientPath, tokenStorePath);
            if (credential == null) {
                log.warn("Google Drive integration disabled: not yet authorized. Run "
                        + "GoogleDriveOAuthSetup.main() once to grant access via your Google account.");
                return null;
            }
            Drive client = new Drive.Builder(
                    GoogleNetHttpTransport.newTrustedTransport(),
                    GsonFactory.getDefaultInstance(),
                    credential
            ).setApplicationName("knowledge-hub").build();
            log.info("Google Drive integration enabled (folderId={})", folderId);
            return client;
        } catch (Exception e) {
            log.warn("Google Drive integration disabled: failed to initialize client", e);
            return null;
        }
    }

    @Override
    public boolean isEnabled() {
        return drive != null;
    }

    @Override
    public UploadedDriveFile upload(String fileName, String contentType, InputStream content) {
        if (!isEnabled()) {
            throw new IllegalStateException("Google Drive integration is not enabled");
        }
        try {
            String existingFileId = findExistingFileId(fileName);
            InputStreamContent mediaContent = new InputStreamContent(contentType, content);

            File uploaded;
            if (existingFileId != null) {
                uploaded = drive.files().update(existingFileId, new File(), mediaContent)
                        .setFields("id, webViewLink")
                        .execute();
            } else {
                File metadata = new File();
                metadata.setName(fileName);
                if (folderId != null && !folderId.isBlank()) {
                    metadata.setParents(Collections.singletonList(folderId));
                }
                uploaded = drive.files().create(metadata, mediaContent)
                        .setFields("id, webViewLink")
                        .execute();
                grantPublicReadAccess(uploaded.getId());
            }

            driveDocumentLinkRepository.save(new DriveDocumentLink(fileName, uploaded.getId(), uploaded.getWebViewLink()));
            log.info("Mirrored document to Google Drive: fileName={}, driveFileId={}", fileName, uploaded.getId());
            return new UploadedDriveFile(uploaded.getId(), uploaded.getWebViewLink());
        } catch (IOException e) {
            log.warn("Failed to mirror document to Google Drive: fileName={}", fileName, e);
            throw new IllegalStateException("Failed to upload to Google Drive: " + fileName, e);
        }
    }

    private String findExistingFileId(String fileName) throws IOException {
        String safeName = fileName.replace("'", "\\'");
        String query = "name = '%s' and trashed = false".formatted(safeName)
                + (folderId != null && !folderId.isBlank() ? " and '%s' in parents".formatted(folderId) : "");
        FileList result = drive.files().list()
                .setQ(query)
                .setSpaces("drive")
                .setFields("files(id)")
                .execute();
        return result.getFiles().isEmpty() ? null : result.getFiles().get(0).getId();
    }

    private void grantPublicReadAccess(String fileId) throws IOException {
        Permission permission = new Permission().setType("anyone").setRole("reader");
        drive.permissions().create(fileId, permission).execute();
    }
}
