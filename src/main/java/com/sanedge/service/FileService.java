package com.sanedge.service;

import org.jboss.resteasy.reactive.multipart.FileUpload;

public interface FileService {
    String createFileImage(FileUpload fileUpload, String targetPath);
    void deleteFileImage(String filePath);
}
