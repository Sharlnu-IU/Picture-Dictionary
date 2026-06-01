package com.picdict.mediaservice.controller;

import com.picdict.mediaservice.model.Image;
import com.picdict.mediaservice.service.ImageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;

@RestController
@RequestMapping("/images")
public class ImageController {

    private static final Logger logger = LoggerFactory.getLogger(ImageController.class);

    @Value("${app.media.storage-path:/var/app/media}")
    private String storagePath;

    private final ImageService imageService;

    @Autowired
    public ImageController(ImageService imageService) {
        this.imageService = imageService;
    }

    @PostMapping("/upload")
    public ResponseEntity<?> uploadImage(@RequestParam("file") MultipartFile file,
            @RequestParam("topicId") Integer topicId,
            @RequestParam("height") Integer height,
            @RequestParam("width") Integer width) {
        try {
            logger.info("Upload request: file={}, topicId={}, height={}, width={}",
                    file.getOriginalFilename(), topicId, height, width);

            // Ensure storage directory exists
            File dir = new File(storagePath + "/images");
            if (!dir.exists()) {
                logger.info("Creating directory: {}", dir.getAbsolutePath());
                dir.mkdirs();
            }

            // Save file to local storage
            String filePath = dir.getAbsolutePath() + "/" + file.getOriginalFilename();
            logger.info("Saving file to: {}", filePath);
            file.transferTo(new File(filePath));

            // Save metadata to DB
            Image image = new Image();
            image.setFilepath(filePath);
            image.setTopicId(topicId);
            image.setHeight(height);
            image.setWidth(width);

            logger.info("Saving image metadata to database");
            Image saved = imageService.saveImage(image);
            logger.info("Image saved successfully with id: {}", saved.getId());

            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            logger.error("Upload failed", e);
            return ResponseEntity.status(500).body("Upload failed: " + e.getMessage());
        }
    }

    @GetMapping("/topic/{topicId}")
    public ResponseEntity<java.util.List<Image>> getImagesByTopic(@PathVariable Integer topicId) {
        java.util.List<Image> images = imageService.getImagesByTopicId(topicId);
        return ResponseEntity.ok(images);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Resource> getImageById(@PathVariable Long id) throws IOException {
        Optional<Image> imageOpt = imageService.getImageById(id);
        if (imageOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Image image = imageOpt.get();
        Path filePath = Paths.get(image.getFilepath());
        File file = filePath.toFile();

        if (!file.exists()) {
            return ResponseEntity.notFound().build();
        }

        Resource resource = new FileSystemResource(file);

        // Determine content type based on file extension
        String contentType = "image/jpeg"; // default
        String filename = file.getName().toLowerCase();
        if (filename.endsWith(".png")) {
            contentType = "image/png";
        } else if (filename.endsWith(".gif")) {
            contentType = "image/gif";
        } else if (filename.endsWith(".webp")) {
            contentType = "image/webp";
        }

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + file.getName() + "\"")
                .body(resource);
    }
}
