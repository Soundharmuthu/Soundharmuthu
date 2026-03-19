package com.example.ott_asset_processing.consumer;

import com.example.ott_asset_processing.configuration.FileEvent;
import com.example.ott_asset_processing.data_model.AssetTable;
import com.example.ott_asset_processing.enums.AssetStatus;
import com.example.ott_asset_processing.enums.FileType;
import com.example.ott_asset_processing.repository.Asset_Repository; // Ensure this points to your JPA sub-package
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@Slf4j

public class AssetConsumer {

    private final Asset_Repository assetRepository;
    /**
     * Constructor injection for the JPA Repository.
     * In strict mode, Spring uses the explicit package scan to provide the correct MySQL bean.
     */
    public AssetConsumer(Asset_Repository assetRepository) {
        this.assetRepository = assetRepository;
    }
    /**
     * Consumes messages from the 1-partition Kafka topic.
     * uses the 'kafkaListenerContainerFactory' to invoke the JsonDeserializer.
     */
    @KafkaListener(
            topics = "file-ingest-topic",
            groupId = "asset-group-v3",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consume(FileEvent event) {
        log.info("📥 Kafka Message Received: {}", event.getFileName());

        try {
            // 1. Resolve FileType from the incoming event string
            FileType resolvedType = FileType.valueOf(event.getFileType().toUpperCase().trim());

            // 2. Map the Kafka event to your JPA Entity
            AssetTable assetEntry = AssetTable.builder()
                    .fileName(event.getFileName())
                    .filePath(event.getFilePath())
                    .fileType(resolvedType)
                    .status(AssetStatus.ON_DISK)
                    .createdDate(LocalDateTime.now())
                    .updatedDate(LocalDateTime.now())
                    .retryCount(0)
                    .contentVersion(0)
                    .build();

            // 3. Save the entry to MySQL
            assetRepository.save(assetEntry);

            log.info("✅ Database Sync: Successfully saved {} to MySQL with status {}",
                    event.getFileName(), AssetStatus.ON_DISK);

        } catch (IllegalArgumentException e) {
            log.error("❌ Validation Error: Invalid FileType '{}' received for file {}",
                    event.getFileType(), event.getFileName());
            // In a real app, you would send this to a Dead Letter Topic (DLT) here
        } catch (Exception e) {
            log.error("❌ Persistence Error: Failed to save asset {} to MySQL", event.getFileName(), e);
            // Re-throwing allows Kafka to handle retries if configured
            throw e;
        }
    }
}