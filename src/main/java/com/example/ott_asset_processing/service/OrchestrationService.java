package com.example.ott_asset_processing.service;


import java.util.List;

public interface OrchestrationService {

    List<Long> getOnDiskMetadataAssets();

    void validateAndUpdate(List<Long> assetIds);
}
