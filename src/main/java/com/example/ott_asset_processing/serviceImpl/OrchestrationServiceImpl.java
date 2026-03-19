package com.example.ott_asset_processing.serviceImpl;

import com.example.ott_asset_processing.data_model.AssetCouchbaseDoc;
import com.example.ott_asset_processing.data_model.AssetTable;
import com.example.ott_asset_processing.data_model.MetadataSource;
import com.example.ott_asset_processing.enums.AssetColumn;
import com.example.ott_asset_processing.enums.AssetStatus;
import com.example.ott_asset_processing.enums.ContentType;
import com.example.ott_asset_processing.enums.FileType;
import com.example.ott_asset_processing.couchBaserepository.AssetCouchbaseRepository;
import com.example.ott_asset_processing.repository.Asset_Repository;
import com.example.ott_asset_processing.repository.MetadataSourceRepository;
import com.example.ott_asset_processing.service.OrchestrationService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
public class OrchestrationServiceImpl implements OrchestrationService {

    private final Asset_Repository assetRepository;
    private final AssetCouchbaseRepository assetCouchbaseRepository;
    private final MetadataSourceRepository metadataSourceRepository;

    @Autowired
    public OrchestrationServiceImpl(Asset_Repository assetRepository,
                                    AssetCouchbaseRepository assetCouchbaseRepository,
                                    MetadataSourceRepository metadataSourceRepository) {
        this.assetRepository = assetRepository;
        this.assetCouchbaseRepository = assetCouchbaseRepository;
        this.metadataSourceRepository = metadataSourceRepository;
    }

    @Override
    @Transactional
    public List<Long> getOnDiskMetadataAssets() {
        return assetRepository.findByStatusAndFileType(AssetStatus.ON_DISK, FileType.SRC_METADATA)
                .stream().map(AssetTable::getAssetId).toList();
    }

    @Override
    @Transactional
    public void validateAndUpdate(List<Long> assetIds) {
        List<AssetTable> assets = assetRepository.findAllById(assetIds);

        for (AssetTable sourceMetadata : assets) {
            String globalError = null;

            try (Reader reader = Files.newBufferedReader(Path.of(sourceMetadata.getFilePath()));
                 CSVParser parser = new CSVParser(reader, CSVFormat.DEFAULT)) {

                List<CSVRecord> records = parser.getRecords();
                if (records.size() < 3) {
                    globalError = "Invalid CSV: No data rows found starting at row 3";
                } else {
                    CSVRecord headerRow = records.get(1);
                    Map<String, Integer> headerMap = new HashMap<>();
                    for (int i = 0; i < headerRow.size(); i++) {
                        headerMap.put(headerRow.get(i).trim(), i);
                    }

                    for (int i = 2; i < records.size(); i++) {
                        CSVRecord row = records.get(i);

                        // 1. Create the Main Entry for this Row
                        AssetTable rowEntry = new AssetTable();
                        rowEntry.setFileName(sourceMetadata.getFileName());
                        rowEntry.setFilePath(sourceMetadata.getFilePath());
                        rowEntry.setFileType(FileType.METADATA);
                        rowEntry.setCreatedDate(LocalDateTime.now());
                        rowEntry.setUpdatedDate(LocalDateTime.now());
                        rowEntry.setWorflowId(2);
                        rowEntry.setStatus(AssetStatus.PROCESSING);

                        String lonTitle = headerMap.containsKey(AssetColumn.LON.getHeader())
                                ? row.get(headerMap.get(AssetColumn.LON.getHeader())).trim() : "";
                        rowEntry.setContentTitle(lonTitle);

                        rowEntry = assetRepository.save(rowEntry);

                        // 2. Validate Row Data
                        String rowValidationError = validateCsvRow(row, headerMap);
                        boolean isValid = (rowValidationError == null);

                        if (isValid) {
                            // 3. Update Row to Success State
                            String exId = row.get(headerMap.get(AssetColumn.EX_ID.getHeader())).trim();
                            rowEntry.setExternalId(exId.isEmpty() ? UUID.randomUUID().toString() : exId);
                            rowEntry.setContentId(UUID.randomUUID().toString().toUpperCase());
                            rowEntry.setContentVersion(1);

                            String rawContentType = row.get(headerMap.get(AssetColumn.CTY.getHeader())).trim();
                            try {
                                rowEntry.setContentType(ContentType.valueOf(rawContentType.toLowerCase()));
                            } catch (IllegalArgumentException e) {
                                log.warn("Unknown ContentType found: {}", rawContentType);
                            }

                            rowEntry.setStatus(AssetStatus.Success);
                            rowEntry.setUpdatedDate(LocalDateTime.now());
                            AssetTable savedMySql = assetRepository.save(rowEntry);

                            // --- ⭐️ INDIVIDUAL METADATA SOURCE LOGIC WITH ENUMS ⭐️ ---
                            Map<AssetColumn, FileType> sourceMapping = new LinkedHashMap<>();
                            sourceMapping.put(AssetColumn.SA_VIDEO, FileType.VIDEO);
                            sourceMapping.put(AssetColumn.SA_16X9, FileType.IMAGE);
                            sourceMapping.put(AssetColumn.SA_2X3, FileType.IMAGE);

                            for (Map.Entry<AssetColumn, FileType> entry : sourceMapping.entrySet()) {
                                AssetColumn col = entry.getKey();
                                FileType enumType = entry.getValue();

                                if (headerMap.containsKey(col.getHeader())) {
                                    String mediaFileName = row.get(headerMap.get(col.getHeader())).trim();

                                    if (!mediaFileName.isEmpty()) {
                                        MetadataSource metadataSource = MetadataSource.builder()
                                                .contentId(savedMySql.getContentId())
                                                .contentVersion(savedMySql.getContentVersion())
                                                .fileName(mediaFileName)
                                                .fileType(enumType) // ⚡️ Uses FileType Enum
                                                .build();

                                        metadataSourceRepository.save(metadataSource);
                                    }
                                }
                            }

                            // --- COUCHBASE DOC LOGIC ---
                            AssetCouchbaseDoc couchDoc = new AssetCouchbaseDoc();
                            couchDoc.setId(savedMySql.getContentId());
                            couchDoc.setStatus("SUCCESS");
                            couchDoc.setContentTitle(lonTitle);
                            couchDoc.setCreatedDate(LocalDate.now());
                            couchDoc.setUpdatedDate(LocalDate.now());

                            List<Map<String, Object>> assetList = new ArrayList<>();
                            addAsset(assetList, AssetColumn.SA_VIDEO.getHeader(), row, headerMap);
                            addAsset(assetList, AssetColumn.SA_16X9.getHeader(), row, headerMap);
                            addAsset(assetList, AssetColumn.SA_2X3.getHeader(), row, headerMap);

                            couchDoc.setAssetName(assetList);
                            assetCouchbaseRepository.save(couchDoc);
                        } else {
                            // Row Validation Failed
                            rowEntry.setStatus(AssetStatus.FAILED);
                            rowEntry.setWorkflowError(rowValidationError);
                            rowEntry.setUpdatedDate(LocalDateTime.now());
                            assetRepository.save(rowEntry);
                        }
                    }
                }
            } catch (Exception e) {
                globalError = "Exception: " + e.getMessage();
                log.error("Fatal error processing file {}: ", sourceMetadata.getFileName(), e);
            }

            // Update original SRC_METADATA trigger record
            sourceMetadata.setStatus(globalError == null ? AssetStatus.Success : AssetStatus.FAILED);
            sourceMetadata.setWorkflowError(globalError);
            assetRepository.save(sourceMetadata);
        }
    }

    private String validateCsvRow(CSVRecord row, Map<String, Integer> headerMap) {
        StringBuilder errorBuilder = new StringBuilder();
        for (AssetColumn col : AssetColumn.values()) {
            String header = col.getHeader();
            if (!headerMap.containsKey(header)) {
                errorBuilder.append("Missing column: ").append(header).append("; ");
                continue;
            }
            String value = row.get(headerMap.get(header)).trim();
            if (col.isMandatory() && value.isEmpty()) {
                errorBuilder.append("Mandatory field '").append(header).append("' is empty; ");
            }
        }
        String errors = errorBuilder.toString();
        return errors.isEmpty() ? null : errors;
    }

    private void addAsset(List<Map<String, Object>> list, String key, CSVRecord row, Map<String, Integer> headerMap) {
        if (!headerMap.containsKey(key)) return;
        String file = row.get(headerMap.get(key)).trim();
        if (!file.isEmpty()) {
            Map<String, Object> map = new HashMap<>();
            map.put("assetId", null);
            map.put(key, file);
            list.add(map);
        }
    }
}