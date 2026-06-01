package com.picdict.vocabservice.controller;

import com.picdict.vocabservice.dto.TranslationDTO;
import com.picdict.vocabservice.service.TranslationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/translations")
public class TranslationController {

    private final TranslationService translationService;

    public TranslationController(TranslationService translationService) {
        this.translationService = translationService;
    }

    /**
     * POST /api/translations
     * Create a new translation
     */
    @PostMapping(produces = "application/json; charset=UTF-8")
    public ResponseEntity<TranslationDTO> createTranslation(@RequestBody TranslationDTO translationDTO) {
        TranslationDTO created = translationService.createTranslation(translationDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * PATCH /api/translations/{id}/audio/{audioId}
     * Update audioId for a translation
     */
    @PatchMapping(value = "/{id}/audio/{audioId}", produces = "application/json; charset=UTF-8")
    public ResponseEntity<TranslationDTO> updateTranslationAudio(
            @PathVariable Long id,
            @PathVariable Long audioId) {
        TranslationDTO updated = translationService.updateTranslationAudio(id, audioId);
        return ResponseEntity.ok(updated);
    }
}
