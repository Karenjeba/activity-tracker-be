package com.sii.trainingtracker.client;

import java.io.InputStream;

public interface GoogleDriveService {

    boolean isEnabled();

    /** Uploads (or replaces) a file in the configured Drive folder, makes it viewable by
     * anyone with the link, and returns the resulting file id + web view link. */
    UploadedDriveFile upload(String fileName, String contentType, InputStream content);

    record UploadedDriveFile(String fileId, String webViewLink) {
    }
}
