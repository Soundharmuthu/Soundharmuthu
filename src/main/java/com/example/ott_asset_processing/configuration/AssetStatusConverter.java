package com.example.ott_asset_processing.configuration;

import com.example.ott_asset_processing.enums.AssetStatus;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class AssetStatusConverter implements AttributeConverter<AssetStatus, String> {

    @Override
    public String convertToDatabaseColumn(AssetStatus status) {
        if (status == null) {
            return null;
        }
        // Converts Java Enum (ON_DISK) -> DB String ("on-disk")
        return status.getDbValue();
    }

    @Override
    public AssetStatus convertToEntityAttribute(String dbData) {
        if (dbData == null) {
            return null;
        }
        // Converts DB String ("on-disk") -> Java Enum (ON_DISK)
        for (AssetStatus status : AssetStatus.values()) {
            if (status.getDbValue().equals(dbData)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown status in database: " + dbData);
    }
}
