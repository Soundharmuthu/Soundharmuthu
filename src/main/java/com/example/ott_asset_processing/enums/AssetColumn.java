package com.example.ott_asset_processing.enums;

public enum AssetColumn {
    CTY("cty", true),
    EX_ID("ex_id", false), // Not mandatory
    LON("lon", true),
    LOD("lod", true),
    SA_VIDEO("sa_video", true),
    SA_16X9("sa_16x9", true),
    SA_2X3("sa_2x3", true);

    private final String header;
    private final boolean mandatory;

    AssetColumn(String header, boolean mandatory) {
        this.header = header;
        this.mandatory = mandatory;
    }

    public String getHeader() {
        return header;
    }

    public boolean isMandatory() {
        return mandatory;
    }
}