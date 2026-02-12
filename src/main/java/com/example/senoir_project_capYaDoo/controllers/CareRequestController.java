package com.example.senoir_project_capYaDoo.controllers;

import com.example.senoir_project_capYaDoo.dto.CareRequest.CareRequestCreateRequest;
import com.example.senoir_project_capYaDoo.dto.CareRequest.CareRequestResponse;
import com.example.senoir_project_capYaDoo.dto.CareRequest.CareSentRequestResponse;
import com.example.senoir_project_capYaDoo.service.CareRequestService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/care")
@RequiredArgsConstructor
public class CareRequestController {

    private final CareRequestService careRequestService;

    // caregiver ส่งคำขอ
    @PostMapping("/request")
    public ResponseEntity<Void> sendRequest(
            @RequestBody CareRequestCreateRequest request
    ) {
        careRequestService.sendCareRequest(request.getUsername());
        return ResponseEntity.ok().build();
    }

    // patient ดูคำขอ ว่ามีใครมาขอดูแลบ้าง
    @GetMapping("/requests")
    public ResponseEntity<List<CareRequestResponse>> getRequests() {
        return ResponseEntity.ok(
                careRequestService.getPendingRequests()
        );
    }

    // caregiver ดูคำขอที่ตัวเองส่งออกไป ว่าส่งไปหาใครแล้วบ้าง (PENDING)
    @GetMapping("/sent-requests")
    public ResponseEntity<List<CareSentRequestResponse>> getSentRequests() {
        return ResponseEntity.ok(
                careRequestService.getSentPendingRequests()
        );
    }

    // patient ตอบรับ / ปฏิเสธ
    @PostMapping("/requests/{id}/respond")
    public ResponseEntity<Void> respond(
            @PathVariable UUID id, //CareRequest ID
            @RequestParam boolean accept
    ) {
        careRequestService.respond(id, accept);
        return ResponseEntity.ok().build();
    }

    // caregiver ยกเลิกคำขอที่ส่งไป
    @DeleteMapping("/sent-requests/{id}")
    public ResponseEntity<Void> cancelSentRequest(
            @PathVariable UUID id
    ) {
        careRequestService.cancelSentRequest(id);
        return ResponseEntity.ok().build();
    }
}

