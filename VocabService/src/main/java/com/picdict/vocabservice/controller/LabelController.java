package com.picdict.vocabservice.controller;

import com.picdict.vocabservice.dto.LabelDTO;
import com.picdict.vocabservice.service.LabelService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

@RestController
@RequestMapping("/api/labels")
public class LabelController {

    private static final Logger log = LoggerFactory.getLogger(LabelController.class);
    private final LabelService labelService;

    public LabelController(LabelService labelService) {
        this.labelService = labelService;
    }

    /**
     * GET /api/labels/topic/{topicId}?language=ar
     * Get all labels for a topic with translations in a specific language
     * 
     * This is the MAIN ENDPOINT your UI will use!
     * 
     * Example: GET /api/labels/topic/1?language=ar
     * Returns all labels for Kitchen topic with Arabic translations
     */
    @GetMapping(value = "/topic/{topicId}", produces = "application/json; charset=UTF-8")
    public ResponseEntity<List<LabelDTO>> getLabelsByTopicAndLanguage(
            @PathVariable Long topicId,
            @RequestParam(required = true) String language) {
        List<LabelDTO> labels = labelService.getLabelsByTopicAndLanguage(topicId, language);
        return ResponseEntity.ok(labels);
    }

    /**
     * GET /api/labels/{id}?language=ar
     * Get a single label by ID with translation in a specific language
     * 
     * Example: GET /api/labels/1?language=fa
     * Returns label #1 with Persian translation
     */
    @GetMapping(value = "/{id}", produces = "application/json; charset=UTF-8")
    public ResponseEntity<LabelDTO> getLabelByIdAndLanguage(
            @PathVariable Long id,
            @RequestParam(required = true) String language) {
        LabelDTO label = labelService.getLabelByIdAndLanguage(id, language);
        return ResponseEntity.ok(label);
    }

    /**
     * POST /api/labels
     * Create a new label
     */
    @PostMapping(produces = "application/json; charset=UTF-8")
    public ResponseEntity<LabelDTO> createLabel(@RequestBody LabelDTO labelDTO) {
        log.info("POST /api/labels received: number={}, x={}, y={}, vocabId={}, topicId={}, categoryId={}",
                labelDTO.getNumber(), labelDTO.getXCoordinate(), labelDTO.getYCoordinate(),
                labelDTO.getVocabularyId(), labelDTO.getTopicId(), labelDTO.getCategoryId());
        LabelDTO created = labelService.createLabel(labelDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * PUT /api/labels/{id}
     * Update label coordinates/number/vocabulary linkage
     */
    @PutMapping(value = "/{id}", produces = "application/json; charset=UTF-8")
    public ResponseEntity<LabelDTO> updateLabel(@PathVariable Long id, @RequestBody LabelDTO labelDTO) {
        LabelDTO updated = labelService.updateLabel(id, labelDTO);
        return ResponseEntity.ok(updated);
    }

    /**
     * DELETE /api/labels/{id}
     */
    @DeleteMapping(value = "/{id}")
    public ResponseEntity<Void> deleteLabel(@PathVariable Long id) {
        labelService.deleteLabel(id);
        return ResponseEntity.noContent().build();
    }
}
