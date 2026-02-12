package com.example.senoir_project_capYaDoo.repository;

import com.example.senoir_project_capYaDoo.entity.NotificationSetting;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface NotificationRepository
        extends JpaRepository<NotificationSetting, UUID> {

    List<NotificationSetting> findByUserId(UUID userId);
    List<NotificationSetting> findByUserIdAndIsActiveTrue(UUID userId);
}