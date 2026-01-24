package com.example.senoir_project_capYaDoo.controllers;

import com.example.senoir_project_capYaDoo.dto.Notification.NotificationRequest;
import com.example.senoir_project_capYaDoo.entity.NotificationSetting;
import com.example.senoir_project_capYaDoo.service.NotificationService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService service;

    // 🔹 helper ดึง userId จาก request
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

    @PostMapping
    public NotificationSetting create(
            HttpServletRequest request,
            @RequestBody NotificationRequest req
    ) {
        UUID userId = getUserId(request);
        return service.create(userId, req);
    }

    @GetMapping
    public List<NotificationSetting> getMine(
            HttpServletRequest request
    ) {
        UUID userId = getUserId(request);
        return service.getByUser(userId);
    }

    @PutMapping("/{id}")
    public NotificationSetting update(
            HttpServletRequest request,
            @PathVariable UUID id,
            @RequestBody NotificationRequest req
    ) {
        UUID userId = getUserId(request);
        return service.update(id, userId, req);
    }

    @DeleteMapping("/{id}")
    public void delete(
            HttpServletRequest request,
            @PathVariable UUID id
    ) {
        UUID userId = getUserId(request);
        service.delete(id, userId);
    }
}
