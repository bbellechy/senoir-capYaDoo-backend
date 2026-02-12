package com.example.senoir_project_capYaDoo.repository;

import com.example.senoir_project_capYaDoo.constants.RequestStatus;
import com.example.senoir_project_capYaDoo.entity.CareRequestEntity;
import com.example.senoir_project_capYaDoo.entity.UsersEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CareRequestRepository
        extends JpaRepository<CareRequestEntity, UUID> {

    List<CareRequestEntity> findByPatientAndStatus(
            UsersEntity patient,
            RequestStatus status
    );

    List<CareRequestEntity> findByCaregiverAndStatus(
            UsersEntity caregiver,
            RequestStatus status
    );

    Optional<CareRequestEntity> findByCaregiverIdAndPatientIdAndStatus(
            UUID caregiverId,
            UUID patientId,
            RequestStatus status
    );
}