package com.example.senoir_project_capYaDoo.controllers;

import com.example.senoir_project_capYaDoo.dto.ChangePassword.ChangePasswordRequestDto;
import com.example.senoir_project_capYaDoo.dto.ForgotPassword.RequestOtpRequestDto;
import com.example.senoir_project_capYaDoo.dto.ForgotPassword.ResetPasswordRequestDto;
import com.example.senoir_project_capYaDoo.dto.ForgotPassword.VerifyOtpRequestDto;
import com.example.senoir_project_capYaDoo.dto.login.LoginRequestDto;
import com.example.senoir_project_capYaDoo.dto.login.LoginResponseDto;
import com.example.senoir_project_capYaDoo.dto.register.RegisterRequestDto;
import com.example.senoir_project_capYaDoo.config.TestSecurityConfig;
import com.example.senoir_project_capYaDoo.service.ChangePasswordService;
import com.example.senoir_project_capYaDoo.service.ForgotPasswordService;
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

    @MockBean
    private ForgotPasswordService forgotPasswordService;

    @Autowired
    private ObjectMapper objectMapper;

    private RegisterRequestDto registerRequest;
    private LoginRequestDto loginRequest;
    private ChangePasswordRequestDto changePasswordRequest;
    private RequestOtpRequestDto requestOtpRequest;
    private VerifyOtpRequestDto verifyOtpRequest;
    private ResetPasswordRequestDto resetPasswordRequest;

    @BeforeEach
    void setUp() {
        registerRequest = new RegisterRequestDto();
        registerRequest.setUsername("testuser");
        registerRequest.setFullName("Test User");
        registerRequest.setPhoneNumber("0812345678");
        registerRequest.setPassword("password123");

        loginRequest = new LoginRequestDto();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("password123");

        changePasswordRequest = new ChangePasswordRequestDto();
        changePasswordRequest.setOldPassword("oldPassword");
        changePasswordRequest.setNewPassword("newPassword");
        changePasswordRequest.setConfirmNewPassword("newPassword");

        requestOtpRequest = new RequestOtpRequestDto();
        requestOtpRequest.setPhoneNumber("0812345678");

        verifyOtpRequest = new VerifyOtpRequestDto();
        verifyOtpRequest.setPhoneNumber("0812345678");
        verifyOtpRequest.setOtpCode("123456");

        resetPasswordRequest = new ResetPasswordRequestDto();
        resetPasswordRequest.setResetToken("token-123");
        resetPasswordRequest.setNewPassword("newPassword");
        resetPasswordRequest.setConfirmNewPassword("newPassword");
    }

    @Test
    void testRegister_Success() throws Exception {
        // Given
        doNothing().when(userService).register(anyString(), anyString(), anyString(), anyString());

        // When & Then
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Register success"))
                .andExpect(jsonPath("$.username").value("testuser"))
                .andExpect(jsonPath("$.fullName").value("Test User"))
                .andExpect(jsonPath("$.phoneNumber").value("0812345678"));

        verify(userService).register("testuser", "Test User", "0812345678", "password123");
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
        doNothing().when(changePasswordService).changePassword(anyString(), anyString(), anyString());

        // When & Then
        mockMvc.perform(put("/api/auth/change-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(changePasswordRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Password changed successfully"));

        verify(changePasswordService).changePassword("oldPassword", "newPassword", "newPassword");
    }

    @Test
    void testRequestForgotPasswordOtp_Success() throws Exception {
        doNothing().when(forgotPasswordService).requestOtp(anyString());

        mockMvc.perform(post("/api/auth/forgot-password/request-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestOtpRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("OTP sent successfully"));

        verify(forgotPasswordService).requestOtp("0812345678");
    }

    @Test
    void testVerifyForgotPasswordOtp_Success() throws Exception {
        when(forgotPasswordService.verifyOtp(anyString(), anyString())).thenReturn("token-123");

        mockMvc.perform(post("/api/auth/forgot-password/verify-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(verifyOtpRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("OTP verified successfully"))
                .andExpect(jsonPath("$.resetToken").value("token-123"));

        verify(forgotPasswordService).verifyOtp("0812345678", "123456");
    }

    @Test
    void testForgotPasswordReset_Success() throws Exception {
        doNothing().when(forgotPasswordService).resetPassword(anyString(), anyString(), anyString());

        mockMvc.perform(post("/api/auth/forgot-password/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(resetPasswordRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Password reset successfully"));

        verify(forgotPasswordService).resetPassword("token-123", "newPassword", "newPassword");
    }
}

