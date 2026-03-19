package com.example.ott_asset_processing.repository;

import com.example.ott_asset_processing.data_model.MetadataSource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MetadataSourceRepository extends JpaRepository<MetadataSource, Long> {
}
