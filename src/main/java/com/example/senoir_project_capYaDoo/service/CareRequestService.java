package com.example.senoir_project_capYaDoo.service;

import com.example.senoir_project_capYaDoo.constants.RequestStatus;
import com.example.senoir_project_capYaDoo.dto.CareRequest.CareRequestResponse;
import com.example.senoir_project_capYaDoo.dto.CareRequest.CareSentRequestResponse;
import com.example.senoir_project_capYaDoo.entity.CareRequestEntity;
import com.example.senoir_project_capYaDoo.entity.UsersEntity;
import com.example.senoir_project_capYaDoo.repository.CareRequestRepository;
import com.example.senoir_project_capYaDoo.repository.UserRepository;
import com.example.senoir_project_capYaDoo.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CareRequestService {

    private final CareRequestRepository careRequestRepository;
    private final UserRepository usersRepository;
    private final SecurityUtil securityUtil;

    // 1️⃣ ส่งคำขอดูแล
    public void sendCareRequest(String patientUsername) {

        UsersEntity caregiver = securityUtil.getCurrentUser();

        UsersEntity patient = usersRepository.findByUsername(patientUsername)
                .orElseThrow(() -> new RuntimeException("User not found"));

        CareRequestEntity request = new CareRequestEntity();
        request.setCaregiver(caregiver);
        request.setPatient(patient);
        request.setStatus(RequestStatus.PENDING);

        careRequestRepository.save(request);
    }

    // 2️⃣ patient ดูคำขอ
    public List<CareRequestResponse> getPendingRequests() {

        UsersEntity patient = securityUtil.getCurrentUser();

        return careRequestRepository
                .findByPatientAndStatus(patient, RequestStatus.PENDING)
                .stream()
                .map(r -> new CareRequestResponse(
                        r.getId(),
                        r.getCaregiver().getUsername(),
                        r.getStatus().name()
                ))
                .toList();
    }

    // 2️⃣ caregiver ดูคำขอที่ส่งออกไป (รอ patient ตอบรับ)
    public List<CareSentRequestResponse> getSentPendingRequests() {

        UsersEntity caregiver = securityUtil.getCurrentUser();

        return careRequestRepository
                .findByCaregiverAndStatus(caregiver, RequestStatus.PENDING)
                .stream()
                .map(r -> new CareSentRequestResponse(
                        r.getId(),
                        r.getPatient().getUsername(),
                        r.getStatus().name()
                ))
                .toList();
    }

    // 3️⃣ patient ตอบรับ / ปฏิเสธ
    public void respond(UUID requestId, boolean accept) {

        UsersEntity patient = securityUtil.getCurrentUser();

        CareRequestEntity request = careRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        // 🔐 เช็คสิทธิ์
        if (!request.getPatient().getId().equals(patient.getId())) {
            throw new RuntimeException("Unauthorized");
        }

        request.setStatus(
                accept ? RequestStatus.ACCEPTED : RequestStatus.REJECTED
        );

        careRequestRepository.save(request);
    }

    // 4️⃣ caregiver ยกเลิกคำขอที่ส่งไป
    public void cancelSentRequest(UUID requestId) {

        UsersEntity caregiver = securityUtil.getCurrentUser();

        CareRequestEntity request = careRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        // 🔐 เช็คสิทธิ์ - เฉพาะ caregiver ที่ส่งคำขอเท่านั้น
        if (!request.getCaregiver().getId().equals(caregiver.getId())) {
            throw new RuntimeException("Unauthorized");
        }

        // ตรวจสอบว่าเป็น PENDING เท่านั้น
        if (request.getStatus() != RequestStatus.PENDING) {
            throw new RuntimeException("Cannot cancel non-pending request");
        }

        // ลบคำขอ
        careRequestRepository.delete(request);
    }
}