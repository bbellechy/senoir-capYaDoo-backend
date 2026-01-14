package com.example.senoir_project_capYaDoo.entity;

import com.example.senoir_project_capYaDoo.constants.RequestStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "care_requests")
@Getter
@Setter
public class CareRequestEntity {

    @Id
    @GeneratedValue
    @Column(columnDefinition = "uuid")
    private UUID id;

    // ผู้ขอเป็นผู้ดูแล
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "caregiver_id", nullable = false)
    private UsersEntity caregiver;

    // ผู้ถูกดูแล
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private UsersEntity patient;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RequestStatus status;

    @Column(insertable = false, updatable = false)
    private LocalDateTime createdAt;
}
