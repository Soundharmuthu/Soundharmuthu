package com.example.ott_asset_processing.serviceImpl;

import com.example.ott_asset_processing.data_model.AssetTable;
import com.example.ott_asset_processing.enums.AssetStatus;
import com.example.ott_asset_processing.enums.FileType;
import com.example.ott_asset_processing.repository.Asset_Repository;
import com.example.ott_asset_processing.service.Asset_Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class Asset_Service_Impl implements Asset_Service {

    private final String basePath;
    private final Asset_Repository asset_Repository;

    @Autowired
    public Asset_Service_Impl(Asset_Repository asset_Repository, @Value("${base_path}") String basePath) {
        this.asset_Repository = asset_Repository;
        this.basePath = basePath;
    }

    @Transactional
    @Override
    public void processAssets(MultipartFile metadataFile,
                              List<MultipartFile> sourceFiles) throws IOException {

        String metadataFolderPath = basePath + "/Metadata";
        String sourceFolderPath = basePath + "/Source";

        createDirIfNotExist(metadataFolderPath);
        createDirIfNotExist(sourceFolderPath);

        // ===============================
        // 1️⃣ Handle Metadata (If Present)
        // ===============================
        if (metadataFile != null && !metadataFile.isEmpty()) {

            String metaFileName = metadataFile.getOriginalFilename();

            if (metaFileName == null) {
                throw new IOException("Metadata filename is null");
            }

            Path metaDest = Paths.get(metadataFolderPath, metaFileName);
            metadataFile.transferTo(metaDest);

            AssetTable metadataEntry = AssetTable.builder()
                    .fileName(metaFileName)
                    .filePath(metaDest.toString())
                    .fileType(FileType.SRC_METADATA)
                    .worflowId(1)
                    .createdDate(LocalDateTime.now())
                    .updatedDate(LocalDateTime.now())
                    .status(AssetStatus.ON_DISK)
                    .build();

            asset_Repository.save(metadataEntry);

            System.out.println("Metadata saved: " + metaFileName);
        }

        // ===============================
        // 2️⃣ Handle Source Files (If Present)
        // ===============================
        if (sourceFiles != null && !sourceFiles.isEmpty()) {

            for (MultipartFile file : sourceFiles) {

                if (file.isEmpty()) continue;

                String fileName = file.getOriginalFilename();
                if (fileName == null) continue;

                Path destPath = Paths.get(sourceFolderPath, fileName);
                file.transferTo(destPath);

                // 🔥 UPDATED LOGIC: Using strictly typed Enums instead of Strings
                FileType detectedType = null;
                if (file.getContentType() != null) {
                    if (file.getContentType().startsWith("image")) {
                        detectedType = FileType.IMAGE; // <-- Using Enum
                    } else if (file.getContentType().startsWith("video")) {
                        detectedType = FileType.VIDEO; // <-- Using Enum
                    }
                }

                AssetTable sourceEntry = AssetTable.builder()
                        .fileName(fileName)
                        .filePath(destPath.toString())
                        .fileType(detectedType) // <-- Safe to pass to builder now!
                        .createdDate(LocalDateTime.now())
                        .updatedDate(LocalDateTime.now())
                        .status(AssetStatus.ON_DISK)
                        .build();

                asset_Repository.save(sourceEntry);

                System.out.println("Source saved: " + fileName);
            }
        }

        System.out.println("Processing completed.");
    }

    // Helper Method
    private void createDirIfNotExist(String dirPath) throws IOException {
        Path path = Paths.get(dirPath);
        if (!Files.exists(path)) {
            Files.createDirectories(path);
        }
    }
}