package com.example.ott_asset_processing.dto;

import jakarta.persistence.Column;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigInteger;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Asset_table_DTO {

    private BigInteger asset_id;
    private  String assetName;
    private String filePath;
    private String status;
    private String encodeConfig;
    private LocalDateTime createdDate;
    private LocalDateTime updatedDate;


}
