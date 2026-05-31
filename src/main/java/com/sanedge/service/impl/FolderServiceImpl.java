package com.sanedge.service.impl;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.sanedge.service.FolderService;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class FolderServiceImpl implements FolderService {
    private static final Logger logger = LoggerFactory.getLogger(FolderServiceImpl.class);

    @Override
    public String createFolder(String basePath, String folderName) {
        try {
            String targetPathStr = "src/main/resources/META-INF/resources/" + basePath + File.separator + folderName;
            Path path = Paths.get(targetPathStr).toAbsolutePath().normalize();
            Files.createDirectories(path);
            logger.info("📁 Folder created/verified at: {}", path);
            return path.toString();
        } catch (IOException e) {
            logger.error("💥 Failed to create folder: basePath={}, folderName={}", basePath, folderName, e);
            return null;
        }
    }
}
