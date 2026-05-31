package com.sanedge.service.impl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import org.jboss.resteasy.reactive.multipart.FileUpload;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.sanedge.service.FileService;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class FileServiceImpl implements FileService {
    private static final Logger logger = LoggerFactory.getLogger(FileServiceImpl.class);

    @Override
    public String createFileImage(FileUpload fileUpload, String targetPathStr) {
        try {
            if (fileUpload == null || fileUpload.uploadedFile() == null) {
                logger.error("❌ FileUpload or temporary file path is null");
                return null;
            }

            Path tempFilePath = fileUpload.uploadedFile();
            Path targetPath = Paths.get(targetPathStr).toAbsolutePath().normalize();

            // Create parent directories if they don't exist
            Files.createDirectories(targetPath.getParent());

            // Copy file to target path
            Files.copy(tempFilePath, targetPath, StandardCopyOption.REPLACE_EXISTING);
            logger.info("💾 File successfully saved to: {}", targetPath);

            String normalizedPath = targetPath.toString().replace("\\", "/");
            int resourcesIdx = normalizedPath.indexOf("META-INF/resources/");
            if (resourcesIdx != -1) {
                return normalizedPath.substring(resourcesIdx + "META-INF/resources/".length());
            }

            return targetPath.toString();
        } catch (IOException e) {
            logger.error("💥 Failed to save file to path: {}", targetPathStr, e);
            return null;
        }
    }

    @Override
    public void deleteFileImage(String filePathStr) {
        if (filePathStr == null || filePathStr.trim().isEmpty()) {
            return;
        }

        try {
            String targetPathStr = "src/main/resources/META-INF/resources/" + filePathStr;
            Path targetPath = Paths.get(targetPathStr).toAbsolutePath().normalize();

            if (Files.exists(targetPath)) {
                Files.delete(targetPath);
                logger.info("🗑️ File successfully deleted: {}", targetPath);
            }
        } catch (IOException e) {
            logger.error("💥 Failed to delete file: {}", filePathStr, e);
        }
    }
}
