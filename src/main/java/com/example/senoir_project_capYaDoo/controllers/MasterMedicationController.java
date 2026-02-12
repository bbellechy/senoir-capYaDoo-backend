package com.example.senoir_project_capYaDoo.controllers;

import com.example.senoir_project_capYaDoo.dto.MedicationName.MasterMedicationNameResponse;
import com.example.senoir_project_capYaDoo.dto.SearchMedication.MedicationSearchResponse;
import com.example.senoir_project_capYaDoo.service.MasterMedicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/master-medications")
@RequiredArgsConstructor
public class MasterMedicationController {
    private final MasterMedicationService masterMedicationService;

    @GetMapping("/search")
    public List<MedicationSearchResponse> searchMedication(
            @RequestParam String keyword) {

        return masterMedicationService.searchMedication(keyword);
    }

    @GetMapping
    public ResponseEntity<List<MasterMedicationNameResponse>> getAllMedications() {
        return ResponseEntity.ok(masterMedicationService.getAllMedicationNames());
    }
}
