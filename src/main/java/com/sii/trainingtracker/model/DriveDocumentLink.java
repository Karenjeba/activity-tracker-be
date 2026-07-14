package com.sii.trainingtracker.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/** Maps an uploaded document's filename to its mirrored Google Drive file, so lessons
 * generated from that file can offer an embeddable, publicly-viewable slide preview. */
@Document(collection = "drive_document_links")
public record DriveDocumentLink(
        @Id String fileName,
        String driveFileId,
        String webViewLink
) {
}
