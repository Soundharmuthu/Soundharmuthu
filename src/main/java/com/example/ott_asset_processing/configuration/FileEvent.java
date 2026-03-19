package com.example.ott_asset_processing.configuration;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor

public class FileEvent {
    private String fileName;
    private String fileType;
    private String filePath; // New field
}

