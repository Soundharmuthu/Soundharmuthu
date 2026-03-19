   package com.example.ott_asset_processing.service;

   import org.springframework.web.multipart.MultipartFile;

   import java.io.IOException;
   import java.util.List;

   public interface Asset_Service {
      public  void processAssets(MultipartFile metadataFile, List<MultipartFile> sourceFile) throws IOException;
   }
