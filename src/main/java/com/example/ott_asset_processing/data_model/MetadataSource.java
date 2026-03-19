package com.example.ott_asset_processing.data_model;

import com.example.ott_asset_processing.enums.FileType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name="metadata_source")
public class MetadataSource {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "metadata_asset_id")
    private Long metadataAssetId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "asset_id", nullable = true)
    private AssetTable asset;

    @Column(name = "content_id")
    private String contentId;

    @Column (name = "content_version")
    private int contentVersion;

    @Column (name = "file_name")
    private  String fileName;

    @Column(name = "file_type")
    private FileType fileType;

}
