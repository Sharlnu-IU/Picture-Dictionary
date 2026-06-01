package com.picdict.vocabservice.controller;

import com.picdict.vocabservice.dto.LanguageDTO;
import com.picdict.vocabservice.service.LanguageService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/languages")
public class LanguageController {

    private final LanguageService languageService;

    public LanguageController(LanguageService languageService) {
        this.languageService = languageService;
    }

    /**
     * GET /api/languages
     * Get all available languages
     */
    @GetMapping
    public ResponseEntity<List<LanguageDTO>> getAllLanguages() {
        List<LanguageDTO> languages = languageService.getAllLanguages();
        return ResponseEntity.ok(languages);
    }

    /**
     * GET /api/languages/{id}
     * Get language by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<LanguageDTO> getLanguageById(@PathVariable Long id) {
        LanguageDTO language = languageService.getLanguageById(id);
        return ResponseEntity.ok(language);
    }

    /**
     * GET /api/languages/code/{code}
     * Get language by code (e.g., "ar", "fa")
     */
    @GetMapping("/code/{code}")
    public ResponseEntity<LanguageDTO> getLanguageByCode(@PathVariable String code) {
        LanguageDTO language = languageService.getLanguageByCode(code);
        return ResponseEntity.ok(language);
    }
}
