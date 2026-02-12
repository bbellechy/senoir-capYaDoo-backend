package com.example.senoir_project_capYaDoo.controllers;

import com.example.senoir_project_capYaDoo.dto.AddMedication.MedicationRequest;
import com.example.senoir_project_capYaDoo.entity.MedicationsEntity;
import com.example.senoir_project_capYaDoo.service.MedicationService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/medications")
@RequiredArgsConstructor
public class MedicationController {

    private final MedicationService medicationService;

    private UUID getUserId(HttpServletRequest request) {
        UUID userId = (UUID) request.getAttribute("userId");
        if (userId == null) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "JWT is missing or invalid"
            );
        }
        return userId;
    }

    @PostMapping("/add")
    public ResponseEntity<MedicationsEntity> createMedication(
            HttpServletRequest httpRequest,
            @RequestBody MedicationRequest request) {

        // Ensure medication is created for the authenticated user (same user used by /api/daily-medication).
        request.setUserId(getUserId(httpRequest));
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

    @GetMapping("/{id}")
    public ResponseEntity<MedicationsEntity> getMedicationById(
            @PathVariable UUID id,
            @RequestParam UUID userId) {

        return ResponseEntity.ok(
                medicationService.getMedicationById(id, userId));
    }
}