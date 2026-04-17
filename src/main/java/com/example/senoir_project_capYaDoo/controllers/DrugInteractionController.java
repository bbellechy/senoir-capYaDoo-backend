package com.example.senoir_project_capYaDoo.controllers;

import com.example.senoir_project_capYaDoo.dto.InteractionCheckResponse;
import com.example.senoir_project_capYaDoo.service.DrugInteractionService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@RestController
@RequestMapping("/api/medications/interactions")
@RequiredArgsConstructor
public class DrugInteractionController {

    private final DrugInteractionService interactionService;

    private UUID getUserId(HttpServletRequest request) {
        UUID userId = (UUID) request.getAttribute("userId");
        if (userId == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "JWT is missing or invalid"
            );
        }
        return userId;
    }

    @GetMapping("/check")
    public ResponseEntity<InteractionCheckResponse> checkInteraction(
            HttpServletRequest request,
            @RequestParam(required = false) String medicationName,
            @RequestParam(required = false) UUID masterMedicationId) {

        UUID userId = getUserId(request);
        InteractionCheckResponse response = interactionService.checkInteraction(userId, medicationName, masterMedicationId);
        return ResponseEntity.ok(response);
    }
}
