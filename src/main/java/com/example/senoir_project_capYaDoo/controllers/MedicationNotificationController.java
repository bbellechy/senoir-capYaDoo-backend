//package com.example.senoir_project_capYaDoo.controllers;
//
//import com.example.senoir_project_capYaDoo.dto.Notification.NotificationRequest;
//import com.example.senoir_project_capYaDoo.dto.Notification.NotificationResponse;
//import com.example.senoir_project_capYaDoo.service.MedicationNotificationService;
//import jakarta.validation.Valid;
//import lombok.RequiredArgsConstructor;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.UUID;
//
//@RestController
//@RequestMapping("/api/notifications")
//@RequiredArgsConstructor
//public class MedicationNotificationController {
//
//    private final MedicationNotificationService service;
//
//    @PostMapping
//    public ResponseEntity<NotificationResponse> create(
//            @Valid @RequestBody NotificationRequest req) {
//        return ResponseEntity.ok(service.create(req));
//    }
//
//    @PutMapping("/{id}")
//    public ResponseEntity<NotificationResponse> update(
//            @PathVariable UUID id,
//            @Valid @RequestBody NotificationRequest req) {
//        return ResponseEntity.ok(service.update(id, req));
//    }
//
//    @DeleteMapping("/{id}")
//    public ResponseEntity<Void> delete(@PathVariable UUID id) {
//        service.delete(id);
//        return ResponseEntity.noContent().build();
//    }
//}
