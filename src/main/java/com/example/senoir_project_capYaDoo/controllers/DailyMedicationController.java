package com.example.senoir_project_capYaDoo.controllers;

import com.example.senoir_project_capYaDoo.dto.Notification.DailyMedicationResponse;
import com.example.senoir_project_capYaDoo.entity.MedicationIntakeEntity;
import com.example.senoir_project_capYaDoo.service.DailyMedicationService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/daily-medication")
@RequiredArgsConstructor
public class DailyMedicationController {

    private final DailyMedicationService service;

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

    @GetMapping
    public List<MedicationIntakeEntity> getDaily(
            HttpServletRequest request,
            @RequestParam LocalDate date,
            @RequestParam(required = false) UUID userId
    ) {
        UUID requesterId = getUserId(request);
        UUID targetUserId = (userId != null) ? userId : requesterId;
        return service.getDailyForUser(targetUserId, requesterId, date);
    }

    @PostMapping("/{id}/take")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void take(
            HttpServletRequest request,
            @PathVariable UUID id
    ) {
        UUID userId = getUserId(request);
        service.markAsTaken(id, userId);
    }

    @PostMapping("/{id}/overdue")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void markOverdue(
            HttpServletRequest request,
            @PathVariable UUID id
    ) {
        UUID userId = getUserId(request);
        service.markAsOverdue(id, userId);
    }
}



