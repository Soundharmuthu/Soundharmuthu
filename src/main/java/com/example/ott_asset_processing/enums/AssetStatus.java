package com.example.ott_asset_processing.enums;

public enum AssetStatus {

    ON_DISK("on-disk"),
 //   READY("Ready"),
    Queued("queued"),
    PROCESSING("In-progress"),
    FAILED("failed"),
    Success("success");

    private final String dbValue;

    AssetStatus(String dbValue) {
        this.dbValue = dbValue;
    }

    public String getDbValue() {
        return dbValue;
    }
}
