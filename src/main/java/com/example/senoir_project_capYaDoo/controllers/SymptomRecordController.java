package com.example.senoir_project_capYaDoo.controllers;

import com.example.senoir_project_capYaDoo.dto.SymptomRecord.SymptomRecordRequest;
import com.example.senoir_project_capYaDoo.dto.SymptomRecord.SymptomRecordResponse;
import com.example.senoir_project_capYaDoo.service.SymptomRecordService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/symptoms")
@RequiredArgsConstructor
public class SymptomRecordController {

    private final SymptomRecordService symptomRecordService;

    /* CREATE */
    @PostMapping
    public ResponseEntity<SymptomRecordResponse> create(
            @Valid @RequestBody SymptomRecordRequest request) {
        return ResponseEntity.ok(symptomRecordService.create(request));
    }

    /* UPDATE */
    @PutMapping("/{id}")
    public ResponseEntity<SymptomRecordResponse> update(
            @PathVariable UUID id,
            @Valid @RequestBody SymptomRecordRequest request) {
        return ResponseEntity.ok(symptomRecordService.update(id, request));
    }

    /* DELETE */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        symptomRecordService.delete(id);
        return ResponseEntity.noContent().build();
    }

    /* GET BY USER */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<SymptomRecordResponse>> getSymptoms(
            @RequestParam UUID userId,
            @RequestParam(required = false) UUID symptomId
    ) {
        return ResponseEntity.ok(
                symptomRecordService.getSymptoms(userId, symptomId)
        );
    }
}