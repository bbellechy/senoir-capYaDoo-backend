package com.example.senoir_project_capYaDoo.controllers;

import com.example.senoir_project_capYaDoo.dto.AddMedication.MedicationRequest;
import com.example.senoir_project_capYaDoo.entity.MedicationsEntity;
import com.example.senoir_project_capYaDoo.service.MedicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/medications")
@RequiredArgsConstructor
public class MedicationController {

    private final MedicationService medicationService;

    @PostMapping("/add")
    public ResponseEntity<MedicationsEntity> createMedication(
            @RequestBody MedicationRequest request) {

        MedicationsEntity saved = medicationService.createMedication(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(saved);
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<MedicationsEntity> updateMedication(
            @PathVariable UUID id,
            @RequestParam UUID userId,
            @RequestBody MedicationRequest request) {

        return ResponseEntity.ok(
                medicationService.updateMedication(id, userId, request));
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMedication(
            @PathVariable UUID id) {

        medicationService.deleteMedication(id);
        return ResponseEntity.noContent().build();
    }

    // SEARCH
    @GetMapping("/search")
    public ResponseEntity<List<MedicationsEntity>> searchMedication(
            @RequestParam UUID userId,
            @RequestParam(required = false) String keyword) {

        return ResponseEntity.ok(
                medicationService.searchMedication(userId, keyword));
    }
}