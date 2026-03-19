package com.example.ott_asset_processing.converter;

import com.example.ott_asset_processing.enums.FileType;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class FileTypeConverter implements AttributeConverter<FileType, String> {

    @Override
    public String convertToDatabaseColumn(FileType attribute) {
        if (attribute == null) {
            return null;
        }
        // When saving to DB, use your custom lowercase string!
        return attribute.getDbValue();
    }

    @Override
    public FileType convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isEmpty()) {
            return null;
        }

        // When reading from DB, find the matching dbValue
        for (FileType type : FileType.values()) {
            // Checks against "src_metadata" or "SRC_METADATA" safely
            if (type.getDbValue().equalsIgnoreCase(dbData) || type.name().equalsIgnoreCase(dbData)) {
                return type;
            }
        }

        // If the DB has weird data, don't crash the app! Just return UNKNOWN.
        System.err.println("Warning: Unknown FileType in Database: " + dbData);
        return FileType.UNKNOWN;
    }
}