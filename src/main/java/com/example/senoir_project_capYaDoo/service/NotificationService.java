package com.example.senoir_project_capYaDoo.service;

import com.example.senoir_project_capYaDoo.dto.Notification.NotificationRequest;
import com.example.senoir_project_capYaDoo.entity.NotificationSetting;
import com.example.senoir_project_capYaDoo.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository repo;

    public NotificationSetting create(UUID userId, NotificationRequest req) {

        NotificationSetting n = new NotificationSetting();
        n.setUserId(userId);
        n.setMedicationName(req.medicationName());
        n.setDays(req.days());
        n.setTimes(
                Arrays.stream(req.times())
                        .map(LocalTime::parse)
                        .toArray(LocalTime[]::new)
        );

        n.setBaseNotificationId(
                Math.abs(UUID.randomUUID().hashCode())
        );
        n.setIsActive(
                req.isActive() != null ? req.isActive() : true
        );
        return repo.save(n);
    }

    public List<NotificationSetting> getByUser(UUID userId) {
        return repo.findByUserId(userId);
    }

    public NotificationSetting update(
            UUID id, UUID userId, NotificationRequest req) {

        NotificationSetting n = repo.findById(id)
                .orElseThrow();

        if (!n.getUserId().equals(userId)) {
            throw new AccessDeniedException("Not yours");
        }

        n.setMedicationName(req.medicationName());
        n.setDays(req.days());
        n.setTimes(
                Arrays.stream(req.times())
                        .map(LocalTime::parse)
                        .toArray(LocalTime[]::new)
        );
        if (req.isActive() != null) {
            n.setIsActive(req.isActive());
        }
        return repo.save(n);
    }

    public void delete(UUID id, UUID userId) {
        NotificationSetting n = repo.findById(id)
                .orElseThrow();

        if (!n.getUserId().equals(userId)) {
            throw new AccessDeniedException("Not yours");
        }

        repo.delete(n);
    }
}


