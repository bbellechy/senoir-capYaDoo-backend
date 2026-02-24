package com.example.senoir_project_capYaDoo.controllers;

import com.example.senoir_project_capYaDoo.dto.Notification.NotificationRequest;
import com.example.senoir_project_capYaDoo.entity.NotificationSetting;
import com.example.senoir_project_capYaDoo.service.NotificationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import com.example.senoir_project_capYaDoo.config.TestSecurityConfig;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = NotificationController.class, excludeAutoConfiguration = {
        org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration.class,
        org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration.class,
        org.springframework.boot.autoconfigure.security.oauth2.resource.servlet.OAuth2ResourceServerAutoConfiguration.class
})
@Import(TestSecurityConfig.class)
@AutoConfigureMockMvc(addFilters = false)
class NotificationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private NotificationService notificationService;

    @Autowired
    private ObjectMapper objectMapper;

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
    }

    @Test
    void testCreate_Success() throws Exception {
        // Given
        when(notificationService.create(any(UUID.class), any(NotificationRequest.class))).thenReturn(notification);

        // When & Then
        mockMvc.perform(post("/api/notifications")
                        .requestAttr("userId", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(notificationId.toString()));

        verify(notificationService).create(eq(userId), any(NotificationRequest.class));
    }

    @Test
    void testGetMine_Success() throws Exception {
        // Given
        List<NotificationSetting> notifications = Arrays.asList(notification);
        when(notificationService.getByUser(any(UUID.class))).thenReturn(notifications);

        // When & Then
        mockMvc.perform(get("/api/notifications")
                        .requestAttr("userId", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(notificationId.toString()));

        verify(notificationService).getByUser(userId);
    }

    @Test
    void testUpdate_Success() throws Exception {
        // Given
        when(notificationService.update(any(UUID.class), any(UUID.class), any(NotificationRequest.class)))
                .thenReturn(notification);

        // When & Then
        mockMvc.perform(put("/api/notifications/{id}", notificationId)
                        .requestAttr("userId", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(notificationId.toString()));

        verify(notificationService).update(eq(notificationId), eq(userId), any(NotificationRequest.class));
    }

    @Test
    void testDelete_Success() throws Exception {
        // Given
        doNothing().when(notificationService).delete(any(UUID.class), any(UUID.class));

        // When & Then
        mockMvc.perform(delete("/api/notifications/{id}", notificationId)
                        .requestAttr("userId", userId))
                .andExpect(status().isOk());

        verify(notificationService).delete(notificationId, userId);
    }
}

