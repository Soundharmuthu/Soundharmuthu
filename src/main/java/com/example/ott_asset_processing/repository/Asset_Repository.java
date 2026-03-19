package com.example.ott_asset_processing.repository;

import com.example.ott_asset_processing.data_model.AssetTable;
import com.example.ott_asset_processing.enums.AssetStatus;
import com.example.ott_asset_processing.enums.FileType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface Asset_Repository extends JpaRepository <AssetTable, Long> {


    @Query("SELECT a FROM AssetTable a WHERE a.fileType = :fileType AND a.status = :status")
    List<AssetTable> findByStatusAndFileType(
            @Param("status") AssetStatus status,
            @Param("fileType") FileType fileType // <-- Changed to Enum
    );

}
