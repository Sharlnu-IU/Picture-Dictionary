package com.picdict.mediaservice.controller;

import com.picdict.mediaservice.model.Audio;
import com.picdict.mediaservice.service.AudioService;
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
@RequestMapping("/audios")
public class AudioController {
    private static final Logger log = LoggerFactory.getLogger(AudioController.class);
    @Value("${app.media.storage-path:/var/app/media}")
    private String storagePath;

    @Value("${app.media.audios-dir:audios}")
    private String audiosDir;

    private final AudioService audioService;

    @Autowired
    public AudioController(AudioService audioService) {
        this.audioService = audioService;
    }

    @PostMapping("/upload")
    public ResponseEntity<Audio> uploadAudio(@RequestParam("file") MultipartFile file,
            @RequestParam("translationId") Integer translationId,
            @RequestParam(value = "languageCode", required = false) String languageCode) throws IOException {

        // Build target directory: storagePath/audios/<languageCode or translationId>
        String subFolder = (languageCode != null && !languageCode.isBlank())
                ? languageCode
                : translationId.toString();

        Path dirPath = Paths.get(storagePath, audiosDir, subFolder);
        java.nio.file.Files.createDirectories(dirPath);

        // Generate unique filename to avoid overwrite
        String original = file.getOriginalFilename() != null ? file.getOriginalFilename() : "audio";
        String ext = "";
        int dot = original.lastIndexOf('.');
        if (dot != -1) {
            ext = original.substring(dot);
        }
        String filename = "translation-" + translationId + "-" + System.currentTimeMillis() + ext;

        // Save file to local storage
        Path targetPath = dirPath.resolve(filename);
        file.transferTo(targetPath.toFile());

        log.info("Saved audio: translationId={}, languageCode={}, path={}", translationId, languageCode, targetPath);

        // Save metadata to DB
        Audio audio = new Audio();
        audio.setFilepath(targetPath.toString());
        audio.setTranslationId(translationId);
        Audio saved = audioService.saveAudio(audio);
        return ResponseEntity.ok(saved);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Resource> getAudioById(@PathVariable Long id) throws IOException {
        Optional<Audio> audioOpt = audioService.getAudioById(id);
        if (audioOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Audio audio = audioOpt.get();
        Path filePath = Paths.get(audio.getFilepath());
        File file = filePath.toFile();

        if (!file.exists()) {
            return ResponseEntity.notFound().build();
        }

        Resource resource = new FileSystemResource(file);

        // Determine content type based on file extension
        String contentType = "audio/mpeg"; // default for mp3
        String filename = file.getName().toLowerCase();
        if (filename.endsWith(".wav")) {
            contentType = "audio/wav";
        } else if (filename.endsWith(".ogg")) {
            contentType = "audio/ogg";
        } else if (filename.endsWith(".m4a")) {
            contentType = "audio/mp4";
        }

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + file.getName() + "\"")
                .body(resource);
    }
}
