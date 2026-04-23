package com.example.senoir_project_capYaDoo.controllers;

import com.example.senoir_project_capYaDoo.dto.Profile.ProfileResponse;
import com.example.senoir_project_capYaDoo.dto.Profile.ProfileUpdateRequest;
import com.example.senoir_project_capYaDoo.service.ProfileService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import com.example.senoir_project_capYaDoo.config.TestSecurityConfig;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = ProfileController.class, excludeAutoConfiguration = {
        org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration.class,
        org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration.class,
        org.springframework.boot.autoconfigure.security.oauth2.resource.servlet.OAuth2ResourceServerAutoConfiguration.class
})
@Import(TestSecurityConfig.class)
@AutoConfigureMockMvc(addFilters = false)
class ProfileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProfileService profileService;

    @Autowired
    private ObjectMapper objectMapper;

    private ProfileResponse profileResponse;
    private ProfileUpdateRequest profileUpdateRequest;
    private UUID userId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        profileResponse = new ProfileResponse(userId, "testuser", "Test User", "+66812345678");
        profileUpdateRequest = new ProfileUpdateRequest();
        profileUpdateRequest.setUsername("testuser2");
        profileUpdateRequest.setFullName("Updated User");
        profileUpdateRequest.setPhoneNumber("0811111111");
    }

    @Test
    void testGetProfile_Success() throws Exception {
        // Given
        when(profileService.getProfileByUsername(anyString())).thenReturn(profileResponse);

        // When & Then
        mockMvc.perform(get("/api/profile")
                        .requestAttr("username", "testuser"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(userId.toString()))
                .andExpect(jsonPath("$.username").value("testuser"))
                .andExpect(jsonPath("$.fullName").value("Test User"))
                .andExpect(jsonPath("$.phoneNumber").value("+66812345678"));

        verify(profileService).getProfileByUsername("testuser");
    }

    @Test
    void testUpdateProfile_Success() throws Exception {
        ProfileResponse updatedResponse = new ProfileResponse(userId, "testuser2", "Updated User", "+66811111111");
        when(profileService.updateProfileByUsername(eq("testuser"), any(ProfileUpdateRequest.class)))
                .thenReturn(updatedResponse);

        mockMvc.perform(put("/api/profile")
                        .requestAttr("username", "testuser")
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(profileUpdateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("testuser2"))
                .andExpect(jsonPath("$.fullName").value("Updated User"))
                .andExpect(jsonPath("$.phoneNumber").value("+66811111111"));

        verify(profileService).updateProfileByUsername(eq("testuser"), any(ProfileUpdateRequest.class));
    }

    @Test
    void testPatchProfile_Success() throws Exception {
        ProfileResponse updatedResponse = new ProfileResponse(userId, "testuser", "Patched User", "+66812345678");
        ProfileUpdateRequest patchRequest = new ProfileUpdateRequest();
        patchRequest.setFullName("Patched User");

        when(profileService.updateProfileByUsername(eq("testuser"), any(ProfileUpdateRequest.class)))
                .thenReturn(updatedResponse);

        mockMvc.perform(patch("/api/profile")
                        .requestAttr("username", "testuser")
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(patchRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("testuser"))
                .andExpect(jsonPath("$.fullName").value("Patched User"))
                .andExpect(jsonPath("$.phoneNumber").value("+66812345678"));

        verify(profileService).updateProfileByUsername(eq("testuser"), any(ProfileUpdateRequest.class));
    }
}

