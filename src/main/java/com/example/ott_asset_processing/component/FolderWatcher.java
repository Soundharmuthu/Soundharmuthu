package com.example.ott_asset_processing.component;

import com.example.ott_asset_processing.configuration.FileEvent;
import com.example.ott_asset_processing.enums.FileType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Component
public class FolderWatcher {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${file-ingest.paths.source}")
    private String sourcePath;

    @Value("${file-ingest.paths.metadata}")
    private String metadataPath;

    public FolderWatcher(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void init() {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        executor.submit(() -> startWatch(sourcePath, "SOURCE"));
        executor.submit(() -> startWatch(metadataPath, "METADATA"));
    }

    private void startWatch(String pathStr, String type) {
        try (WatchService watcher = FileSystems.getDefault().newWatchService()) {
            Path path = Paths.get(pathStr);
            path.register(watcher, StandardWatchEventKinds.ENTRY_CREATE);

            while (true) {
                WatchKey key = watcher.take();
                for (WatchEvent<?> event : key.pollEvents()) {
                    Path fileName = (Path) event.context();
                    Path fullPath = path.resolve(fileName);

                    // Wait a split second for the file to be fully written to disk
                    Thread.sleep(100);

                    // DYNAMIC DETECTION: No hardcoded .mp4 or .jpg
                    FileType resolvedType = determineFileType(fullPath);

                    FileEvent kafkaEvent = new FileEvent(
                            fileName.toString(),
                            resolvedType.name(),
                            fullPath.toString()
                    );

                    if (resolvedType == FileType.UNKNOWN) {
                        // Send to Dead Letter Topic for manual review
                        kafkaTemplate.send("file-ingest-dead-letter", fileName.toString(), kafkaEvent);
                        System.err.println("ALERT: Unknown file type detected. Sent to Dead Letter Topic: " + fileName);
                    } else {
                        // Standard flow
                        kafkaTemplate.send("file-ingest-topic", fileName.toString(), kafkaEvent);
                    }
                }
                key.reset();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Logic to identify file types
    private FileType determineFileType(Path filePath) {
        String name = filePath.getFileName().toString().toLowerCase();
        try {
            String contentType = Files.probeContentType(filePath);
            if (contentType != null) {
                if (contentType.startsWith("video")) return FileType.VIDEO;
                if (contentType.startsWith("image")) return FileType.IMAGE;
            }
            // Fallback check for extensions if probeContentType fails
            if (name.endsWith(".csv")) {
                return FileType.SRC_METADATA;
            }
        } catch (IOException e) {
            System.err.println("Could not determine file type: " + e.getMessage());
        }
        return FileType.UNKNOWN;
    }
}
