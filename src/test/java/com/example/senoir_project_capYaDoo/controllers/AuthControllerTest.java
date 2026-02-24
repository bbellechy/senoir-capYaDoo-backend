package com.example.senoir_project_capYaDoo.controllers;

import com.example.senoir_project_capYaDoo.dto.ChangePassword.ChangePasswordRequestDto;
import com.example.senoir_project_capYaDoo.dto.login.LoginRequestDto;
import com.example.senoir_project_capYaDoo.dto.login.LoginResponseDto;
import com.example.senoir_project_capYaDoo.dto.register.RegisterRequestDto;
import com.example.senoir_project_capYaDoo.dto.register.RegisterResponseDto;
import com.example.senoir_project_capYaDoo.config.TestSecurityConfig;
import com.example.senoir_project_capYaDoo.service.ChangePasswordService;
import com.example.senoir_project_capYaDoo.service.LoginService;
import com.example.senoir_project_capYaDoo.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = AuthController.class, excludeAutoConfiguration = {
        org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration.class,
        org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration.class,
        org.springframework.boot.autoconfigure.security.oauth2.resource.servlet.OAuth2ResourceServerAutoConfiguration.class
})
@Import(TestSecurityConfig.class)
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @MockBean
    private LoginService loginService;

    @MockBean
    private ChangePasswordService changePasswordService;

    @Autowired
    private ObjectMapper objectMapper;

    private RegisterRequestDto registerRequest;
    private LoginRequestDto loginRequest;
    private ChangePasswordRequestDto changePasswordRequest;

    @BeforeEach
    void setUp() {
        registerRequest = new RegisterRequestDto();
        registerRequest.setUsername("testuser");
        registerRequest.setFullName("Test User");
        registerRequest.setPassword("password123");

        loginRequest = new LoginRequestDto();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("password123");

        changePasswordRequest = new ChangePasswordRequestDto();
        changePasswordRequest.setOldPassword("oldPassword");
        changePasswordRequest.setNewPassword("newPassword");
    }

    @Test
    void testRegister_Success() throws Exception {
        // Given
        doNothing().when(userService).register(anyString(), anyString(), anyString());

        // When & Then
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Register success"))
                .andExpect(jsonPath("$.username").value("testuser"))
                .andExpect(jsonPath("$.fullName").value("Test User"));

        verify(userService).register("testuser", "Test User", "password123");
    }

    @Test
    void testLogin_Success() throws Exception {
        // Given
        LoginResponseDto loginResponse = new LoginResponseDto("test-token");
        when(loginService.login(anyString(), anyString())).thenReturn(loginResponse);

        // When & Then
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("test-token"));

        verify(loginService).login("testuser", "password123");
    }

    @Test
    void testChangePassword_Success() throws Exception {
        // Given
        doNothing().when(changePasswordService).changePassword(anyString(), anyString());

        // When & Then
        mockMvc.perform(put("/api/auth/change-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(changePasswordRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Password changed successfully"));

        verify(changePasswordService).changePassword("oldPassword", "newPassword");
    }
}

