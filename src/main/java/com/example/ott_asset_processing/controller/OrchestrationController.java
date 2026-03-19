package com.example.ott_asset_processing.controller;


import com.example.ott_asset_processing.service.OrchestrationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orchestration")
public class OrchestrationController {

    private final OrchestrationService orchestrationService;

    public OrchestrationController(OrchestrationService orchestrationService) {
        this.orchestrationService = orchestrationService;
    }

    @GetMapping("/pending-metadata")
    public ResponseEntity<?> getPendingMetadata() {

        List<Long> assetIds =
                orchestrationService.getOnDiskMetadataAssets();

        if (assetIds.isEmpty()) {
            return ResponseEntity.ok(
                    Map.of("status", "NO_PENDING")
            );
        }

        return ResponseEntity.ok(
                Map.of(
                        "assetIds", assetIds
                )
        );
    }

    @PostMapping("/metadata/validate")
    public ResponseEntity<String> validateMetadata(
            @RequestBody List<Long> assetIds) {

        orchestrationService.validateAndUpdate(assetIds);

        return ResponseEntity.ok("Processing Completed");
    }

}
