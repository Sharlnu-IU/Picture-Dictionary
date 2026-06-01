package com.picdict.vocabservice.controller;

import com.picdict.vocabservice.dto.VocabularyDTO;
import com.picdict.vocabservice.service.VocabularyService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vocabulary")
public class VocabularyController {

    private final VocabularyService vocabularyService;

    public VocabularyController(VocabularyService vocabularyService) {
        this.vocabularyService = vocabularyService;
    }

    /**
     * GET /api/vocabulary
     * Get all vocabulary items with all translations
     */
    @GetMapping(produces = "application/json; charset=UTF-8")
    public ResponseEntity<List<VocabularyDTO>> getAllVocabulary() {
        List<VocabularyDTO> vocabulary = vocabularyService.getAllVocabulary();
        return ResponseEntity.ok(vocabulary);
    }

    /**
     * GET /api/vocabulary/{id}
     * Get vocabulary by ID with all translations
     */
    @GetMapping(value = "/{id}", produces = "application/json; charset=UTF-8")
    public ResponseEntity<VocabularyDTO> getVocabularyById(@PathVariable Long id) {
        VocabularyDTO vocabulary = vocabularyService.getVocabularyById(id);
        return ResponseEntity.ok(vocabulary);
    }

    /**
     * GET /api/vocabulary/{id}?language=ar
     * Get vocabulary by ID with translation for specific language
     */
    @GetMapping(value = "/{id}", params = "language", produces = "application/json; charset=UTF-8")
    public ResponseEntity<VocabularyDTO> getVocabularyByIdForLanguage(
            @PathVariable Long id,
            @RequestParam String language) {
        VocabularyDTO vocabulary = vocabularyService.getVocabularyByIdForLanguage(id, language);
        return ResponseEntity.ok(vocabulary);
    }

    /**
     * POST /api/vocabulary
     * Create a new vocabulary entry
     */
    @PostMapping(produces = "application/json; charset=UTF-8")
    public ResponseEntity<VocabularyDTO> createVocabulary(@RequestBody VocabularyDTO vocabularyDTO) {
        VocabularyDTO created = vocabularyService.createVocabulary(vocabularyDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
}
