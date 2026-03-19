package com.example.ott_asset_processing.controller;

import com.example.ott_asset_processing.service.Asset_Service;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

@RestController
@RequestMapping("/api/upload")
public class Asset_Controller {

    private final Asset_Service assetService;

    public Asset_Controller(Asset_Service assetService) {
        this.assetService = assetService;
    }

    @PostMapping("/csv")
    public ResponseEntity<?> uploadCsv(
            @RequestParam(value = "file", required = false) MultipartFile metadataFile,
            @RequestParam(value = "source", required = false) List<MultipartFile> sourceFiles
    ) {

        try {

            // ❌ If nothing provided
            if ((metadataFile == null || metadataFile.isEmpty()) &&
                    (sourceFiles == null || sourceFiles.isEmpty())) {

                return ResponseEntity.badRequest()
                        .body("Error: Please upload at least metadata or source file.");
            }

            // ✅ Validate metadata only if present
            if (metadataFile != null && !metadataFile.isEmpty()) {
                if (!isCsv(metadataFile)) {
                    return ResponseEntity.badRequest()
                            .body("Error: Metadata file must be .csv");
                }
            }

            // ✅ Validate source only if present
            if (sourceFiles != null && !sourceFiles.isEmpty()) {

                for (MultipartFile file : sourceFiles) {

                    String filename = file.getOriginalFilename();

                    if (filename == null || !isValidExtension(filename)) {
                        return ResponseEntity.badRequest()
                                .body("Invalid file type: " + filename);
                    }
                }
            }

            // Call service
            assetService.processAssets(metadataFile, sourceFiles);

            return ResponseEntity.ok("Upload successful");

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError()
                    .body("Unexpected Error: " + e.getMessage());
        }
    }

    // --- Helper Methods to keep code clean ---

    private boolean isCsv(MultipartFile file) {
        String name = file.getOriginalFilename();
        return name != null && name.toLowerCase().endsWith(".csv");
    }

    private boolean isValidExtension(String filename) {
        String lowerCase = filename.toLowerCase();
        return lowerCase.endsWith(".mp4") ||
                lowerCase.endsWith(".ts")  ||
                lowerCase.endsWith(".mov") ||
                lowerCase.endsWith(".png") || // Added for Images
                lowerCase.endsWith(".jpg") || // Added for Images
                lowerCase.endsWith(".jpeg");  // Added for Images
    }
}