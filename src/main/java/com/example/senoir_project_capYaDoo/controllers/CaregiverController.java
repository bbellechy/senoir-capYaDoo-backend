package com.example.senoir_project_capYaDoo.controllers;

import com.example.senoir_project_capYaDoo.dto.CaregiverPatient.CaregiverPatientResponse;
import com.example.senoir_project_capYaDoo.service.CareRelationshipService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/caregiver")
@RequiredArgsConstructor
public class CaregiverController {

    private final CareRelationshipService careRelationshipService;

    @GetMapping("/patients")
    public ResponseEntity<List<CaregiverPatientResponse>> getMyPatients() {
        return ResponseEntity.ok(
                careRelationshipService.getMyPatients()
        );
    }

    @DeleteMapping("/patients/{patientId}")
    public ResponseEntity<Void> deletePatient(
            @PathVariable UUID patientId
    ) {
        careRelationshipService.deletePatient(patientId);
        return ResponseEntity.noContent().build(); // 204
    }
}
