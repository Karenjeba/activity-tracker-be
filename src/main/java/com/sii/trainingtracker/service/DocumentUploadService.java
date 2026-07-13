package com.sii.trainingtracker.service;

import com.sii.trainingtracker.dto.UploadedDocumentDto;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface DocumentUploadService {

    List<UploadedDocumentDto> upload(List<MultipartFile> files, String uploaderId, String uploaderRole);

    List<UploadedDocumentDto> list();

    void delete(String filename);

    Resource loadAsResource(String filename);
}
