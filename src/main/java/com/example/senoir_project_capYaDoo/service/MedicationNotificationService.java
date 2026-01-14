//package com.example.senoir_project_capYaDoo.service;
//
//import com.example.senoir_project_capYaDoo.dto.Notification.NotificationRequest;
//import com.example.senoir_project_capYaDoo.dto.Notification.NotificationResponse;
//import com.example.senoir_project_capYaDoo.entity.MedicationNotificationEntity;
//import com.example.senoir_project_capYaDoo.repository.MedicationNotificationRepository;
//import lombok.RequiredArgsConstructor;
//import org.springframework.stereotype.Service;
//
//import java.util.UUID;
//
//@Service
//@RequiredArgsConstructor
//public class MedicationNotificationService {
//
//    private final MedicationNotificationRepository medicationNotificationRepository;
//
//    public NotificationResponse create(NotificationRequest req) {
//        MedicationNotificationEntity e = new MedicationNotificationEntity();
//        map(req, e);
//        return toResponse(medicationNotificationRepository.save(e));
//    }
//
//    public NotificationResponse update(UUID id, NotificationRequest req) {
//        MedicationNotificationEntity e = medicationNotificationRepository.findById(id)
//                .orElseThrow(() -> new RuntimeException("Not found"));
//        map(req, e);
//        return toResponse(medicationNotificationRepository.save(e));
//    }
//
//    public void delete(UUID id) {
//        medicationNotificationRepository.deleteById(id);
//    }
//
//    private void map(NotificationRequest r, MedicationNotificationEntity e) {
//        e.setMedicationName(r.getMedicationName());
//        e.setNotifyTime(r.getNotifyTime());
//        e.setNotifyDays(r.getNotifyDays());
//        e.setUserId(r.getUserId());
//    }
//
//    private NotificationResponse toResponse(MedicationNotificationEntity e) {
//        return new NotificationResponse(
//                e.getId(),
//                e.getMedicationName(),
//                e.getNotifyTime(),
//                e.getNotifyDays(),
//                e.getUserId(),
//                e.getActive()
//        );
//    }
//}
//
