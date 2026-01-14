//package com.example.senoir_project_capYaDoo.scheduler;
//
//import com.example.senoir_project_capYaDoo.repository.MedicationNotificationRepository;
//import lombok.RequiredArgsConstructor;
//import org.springframework.scheduling.annotation.Scheduled;
//import org.springframework.stereotype.Component;
//
//import java.time.LocalDate;
//import java.time.LocalTime;
//
//@Component
//@RequiredArgsConstructor
//public class NotificationScheduler {
//
//    private final MedicationNotificationRepository repo;
//    private final FcmService fcmService;
//
//    @Scheduled(cron = "0 * * * * *") // ทุก 1 นาที
//    public void sendNotifications() {
//
//        LocalTime now = LocalTime.now().withSecond(0);
//        String today = LocalDate.now()
//                .getDayOfWeek()
//                .name()
//                .substring(0,3); // MON
//
//        repo.findByNotifyTimeAndIsActiveTrue(now)
//                .stream()
//                .filter(n -> n.getNotifyDays().contains(today))
//                .forEach(fcmService::send);
//    }
//}
