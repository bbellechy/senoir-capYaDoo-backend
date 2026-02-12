package com.example.senoir_project_capYaDoo.service;

import com.example.senoir_project_capYaDoo.constants.RequestStatus;
import com.example.senoir_project_capYaDoo.dto.CaregiverPatient.CaregiverPatientResponse;
import com.example.senoir_project_capYaDoo.entity.CareRequestEntity;
import com.example.senoir_project_capYaDoo.entity.UsersEntity;
import com.example.senoir_project_capYaDoo.repository.CareRequestRepository;
import com.example.senoir_project_capYaDoo.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CareRelationshipService {

    private final CareRequestRepository careRequestRepository;
    private final SecurityUtil securityUtil;

    public List<CaregiverPatientResponse> getMyPatients() {

        // 1️⃣ คนที่ login อยู่ = caregiver
        UsersEntity caregiver = securityUtil.getCurrentUser();

        // 2️⃣ หา care request ที่ ACCEPTED
        List<CareRequestEntity> acceptedRequests =
                careRequestRepository.findByCaregiverAndStatus(
                        caregiver,
                        RequestStatus.ACCEPTED
                );

        // 3️⃣ map เป็น response
        return acceptedRequests.stream()
                .map(req -> new CaregiverPatientResponse(
                        req.getPatient().getId(),
                        req.getPatient().getUsername(),
                        req.getPatient().getFullName()
                ))
                .toList();
    }

    public void deletePatient(UUID patientId) {

        // คนที่ login = caregiver
        UsersEntity caregiver = securityUtil.getCurrentUser();

        // หา care request ที่เป็น ACCEPTED
        CareRequestEntity careRequest = careRequestRepository
                .findByCaregiverIdAndPatientIdAndStatus(
                        caregiver.getId(),
                        patientId,
                        RequestStatus.ACCEPTED
                )
                .orElseThrow(() -> new RuntimeException("Care relationship not found"));

        // ลบความสัมพันธ์
        careRequestRepository.delete(careRequest);
    }
}
