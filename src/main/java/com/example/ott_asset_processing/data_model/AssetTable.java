package com.example.ott_asset_processing.data_model;

import com.example.ott_asset_processing.configuration.AssetStatusConverter;
import com.example.ott_asset_processing.enums.AssetStatus;
import com.example.ott_asset_processing.enums.ContentType;
import com.example.ott_asset_processing.enums.FileType;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "media_asset")
public class AssetTable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column (name = "asset_id")
    private Long assetId;

    @Column (name = "parent_asset_id")
    private Long parentAssetId;

   @Column (name = "file_name")
    private  String fileName;

    @Column (name = "file_path")
    private String filePath;


    @Column(name = "file_type")
    private FileType fileType;

    @Column (name = "retry_count")
    private int retryCount;

    @Column (name = "content_version")
    private int contentVersion;

    @Column(name = "status")
    @Convert(converter = AssetStatusConverter.class)
    private AssetStatus status;

 @Column(name = "workflow_id")
 public Integer worflowId;

    @Column(name = "content_id")
    public String contentId;

    @Enumerated(EnumType.STRING)
    @Column(name = "content_type")
    public ContentType contentType;

    @Column(name = "content_title")
    public String contentTitle;

    @Column(name = "workflow_error",columnDefinition = "TEXT")
    private String workflowError;

    @Column(name = "external_id")
    private String externalId;

    @Column(name = "encode_config")
    private String encodeConfig;

    @Column(name ="created_date")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private LocalDateTime createdDate;

    @Column(name ="updated_date")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private LocalDateTime updatedDate;

    @OneToOne(mappedBy = "asset", cascade = CascadeType.ALL)
    private MetadataSource metadataSource;



}
