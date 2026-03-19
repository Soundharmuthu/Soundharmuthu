package com.example.ott_asset_processing.couchBaserepository;

import com.example.ott_asset_processing.data_model.AssetCouchbaseDoc;
import org.springframework.data.couchbase.repository.CouchbaseRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AssetCouchbaseRepository  extends CouchbaseRepository <AssetCouchbaseDoc, String>{
}
