package com.example.ott_asset_processing.data_model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.couchbase.core.mapping.Document;
import org.springframework.data.couchbase.core.mapping.Field;
import org.springframework.data.couchbase.core.mapping.id.GeneratedValue;
import org.springframework.data.couchbase.core.mapping.id.GenerationStrategy;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Data
@Document
public class AssetCouchbaseDoc {

    @Id
    @GeneratedValue(strategy = GenerationStrategy.UNIQUE)
    private String id; // This will stay null until the .save() method is called

    @Field
    private String status;

    @Field
    private String contentTitle;

    @Field
    private String contentDescription;

    @Field
    private LocalDate createdDate;

    @Field
    private LocalDate updatedDate;

    @Field
    private List<Map<String, Object>> assetName;
}