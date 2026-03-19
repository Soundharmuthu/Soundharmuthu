package com.example.ott_asset_processing.enums;

public enum FileType {
    SRC_METADATA("src_metadata"),
    IMAGE("image"),
    VIDEO("video"),
    METADATA("metadata"),
    UNKNOWN("unknown");

    private final String dbValue;

    FileType(String dbValue) {
        this.dbValue = dbValue;
    }

    public String getDbValue() {
        return dbValue;
    }
}