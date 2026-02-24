package com.example.senoir_project_capYaDoo.service;

import com.example.senoir_project_capYaDoo.dto.Notification.NotificationRequest;
import com.example.senoir_project_capYaDoo.entity.NotificationSetting;
import com.example.senoir_project_capYaDoo.repository.NotificationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationRepository repo;

    @InjectMocks
    private NotificationService notificationService;

    private UUID userId;
    private UUID notificationId;
    private NotificationRequest request;
    private NotificationSetting notification;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        notificationId = UUID.randomUUID();

        request = new NotificationRequest(
                "Test Medication",
                new Integer[]{1, 2, 3},
                new String[]{"08:00", "20:00"},
                true
        );

        notification = new NotificationSetting();
        notification.setId(notificationId);
        notification.setUserId(userId);
        notification.setMedicationName("Test Medication");
        notification.setDays(new Integer[]{1, 2, 3});
        notification.setTimes(new LocalTime[]{LocalTime.of(8, 0), LocalTime.of(20, 0)});
        notification.setIsActive(true);
    }

    @Test
    void testCreate_Success() {
        // Given
        when(repo.save(any(NotificationSetting.class))).thenAnswer(invocation -> {
            NotificationSetting n = invocation.getArgument(0);
            n.setId(notificationId);
            return n;
        });

        // When
        NotificationSetting result = notificationService.create(userId, request);

        // Then
        assertNotNull(result);
        assertEquals(userId, result.getUserId());
        assertEquals(request.medicationName(), result.getMedicationName());
        verify(repo).save(any(NotificationSetting.class));
    }

    @Test
    void testCreate_WithNullIsActive() {
        // Given
        NotificationRequest requestWithNull = new NotificationRequest(
                "Test Medication",
                new Integer[]{1, 2, 3},
                new String[]{"08:00", "20:00"},
                null
        );
        when(repo.save(any(NotificationSetting.class))).thenAnswer(invocation -> {
            NotificationSetting n = invocation.getArgument(0);
            n.setId(notificationId);
            return n;
        });

        // When
        NotificationSetting result = notificationService.create(userId, requestWithNull);

        // Then
        assertNotNull(result);
        assertTrue(result.getIsActive()); // Should default to true
        verify(repo).save(any(NotificationSetting.class));
    }

    @Test
    void testGetByUser_Success() {
        // Given
        when(repo.findByUserId(userId)).thenReturn(Arrays.asList(notification));

        // When
        List<NotificationSetting> results = notificationService.getByUser(userId);

        // Then
        assertNotNull(results);
        assertEquals(1, results.size());
        assertEquals(notificationId, results.get(0).getId());
        verify(repo).findByUserId(userId);
    }

    @Test
    void testUpdate_Success() {
        // Given
        NotificationRequest updateRequest = new NotificationRequest(
                "Updated Medication",
                new Integer[]{1, 2, 3, 4},
                new String[]{"09:00", "21:00"},
                false
        );
        when(repo.findById(notificationId)).thenReturn(Optional.of(notification));
        when(repo.save(any(NotificationSetting.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        NotificationSetting result = notificationService.update(notificationId, userId, updateRequest);

        // Then
        assertNotNull(result);
        assertEquals("Updated Medication", result.getMedicationName());
        assertFalse(result.getIsActive());
        verify(repo).findById(notificationId);
        verify(repo).save(notification);
    }

    @Test
    void testUpdate_NotFound() {
        // Given
        when(repo.findById(notificationId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(Exception.class, () -> {
            notificationService.update(notificationId, userId, request);
        });

        verify(repo).findById(notificationId);
        verify(repo, never()).save(any(NotificationSetting.class));
    }

    @Test
    void testUpdate_Unauthorized() {
        // Given
        UUID otherUserId = UUID.randomUUID();
        when(repo.findById(notificationId)).thenReturn(Optional.of(notification));

        // When & Then
        AccessDeniedException exception = assertThrows(AccessDeniedException.class, () -> {
            notificationService.update(notificationId, otherUserId, request);
        });

        assertEquals("Not yours", exception.getMessage());
        verify(repo).findById(notificationId);
        verify(repo, never()).save(any(NotificationSetting.class));
    }

    @Test
    void testUpdate_WithNullIsActive() {
        // Given
        NotificationRequest updateRequest = new NotificationRequest(
                "Updated Medication",
                new Integer[]{1, 2, 3},
                new String[]{"08:00", "20:00"},
                null
        );
        when(repo.findById(notificationId)).thenReturn(Optional.of(notification));
        when(repo.save(any(NotificationSetting.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        NotificationSetting result = notificationService.update(notificationId, userId, updateRequest);

        // Then
        assertNotNull(result);
        // isActive should remain unchanged when null
        verify(repo).findById(notificationId);
        verify(repo).save(notification);
    }

    @Test
    void testDelete_Success() {
        // Given
        when(repo.findById(notificationId)).thenReturn(Optional.of(notification));

        // When
        notificationService.delete(notificationId, userId);

        // Then
        verify(repo).findById(notificationId);
        verify(repo).delete(notification);
    }

    @Test
    void testDelete_NotFound() {
        // Given
        when(repo.findById(notificationId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(Exception.class, () -> {
            notificationService.delete(notificationId, userId);
        });

        verify(repo).findById(notificationId);
        verify(repo, never()).delete(any(NotificationSetting.class));
    }

    @Test
    void testDelete_Unauthorized() {
        // Given
        UUID otherUserId = UUID.randomUUID();
        when(repo.findById(notificationId)).thenReturn(Optional.of(notification));

        // When & Then
        AccessDeniedException exception = assertThrows(AccessDeniedException.class, () -> {
            notificationService.delete(notificationId, otherUserId);
        });

        assertEquals("Not yours", exception.getMessage());
        verify(repo).findById(notificationId);
        verify(repo, never()).delete(any(NotificationSetting.class));
    }
}

