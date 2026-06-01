// this is so the DB can access locally stored media files (images/audios)
// location: var/app/media/images or var/app/media/audios
package com.picdict.mediaservice.config;

import java.nio.file.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;

@Configuration
public class MediaStorageConfig {
   @Value("${app.media.storage-path}")
   private String storagePath;

   @Bean
   public Path mediaStoragePath() {
      return Paths.get(storagePath);
   }
}
