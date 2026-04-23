package com.example.senoir_project_capYaDoo.service;

import com.example.senoir_project_capYaDoo.entity.UsersEntity;
import com.example.senoir_project_capYaDoo.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.ArgumentCaptor;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ForgotPasswordServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private SmsSenderService smsSenderService;

    @InjectMocks
    private ForgotPasswordService forgotPasswordService;

    private UsersEntity testUser;

    @BeforeEach
    void setUp() {
        testUser = new UsersEntity();
        testUser.setUsername("testuser");
        testUser.setPhoneNumber("+66812345678");
        testUser.setPassword("$2a$10$hashedpassword");

        ReflectionTestUtils.setField(forgotPasswordService, "otpTtlMinutes", 5L);
        ReflectionTestUtils.setField(forgotPasswordService, "resetTokenTtlMinutes", 10L);
    }

    @Test
    void testRequestOtp_Success() {
        when(userRepository.findByPhoneNumber("+66812345678")).thenReturn(Optional.of(testUser));

        forgotPasswordService.requestOtp("0812345678");

        verify(userRepository).findByPhoneNumber("+66812345678");
        verify(smsSenderService).sendOtp(eq("+66812345678"), anyString());
    }

    @Test
    void testVerifyOtpAndResetPassword_Success() {
        when(userRepository.findByPhoneNumber("+66812345678")).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("newPassword", testUser.getPassword())).thenReturn(false);
        when(passwordEncoder.encode("newPassword")).thenReturn("new-hash");

        forgotPasswordService.requestOtp("0812345678");
        ArgumentCaptor<String> otpCaptor = ArgumentCaptor.forClass(String.class);
        verify(smsSenderService).sendOtp(eq("+66812345678"), otpCaptor.capture());
        String sentOtp = otpCaptor.getValue();

        String resetToken = forgotPasswordService.verifyOtp("0812345678", sentOtp);
        forgotPasswordService.resetPassword(resetToken, "newPassword", "newPassword");

        verify(passwordEncoder).encode("newPassword");
        verify(userRepository).save(any(UsersEntity.class));
    }

    @Test
    void testVerifyOtp_WrongCode() {
        when(userRepository.findByPhoneNumber("+66812345678")).thenReturn(Optional.of(testUser));

        forgotPasswordService.requestOtp("0812345678");

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> forgotPasswordService.verifyOtp("0812345678", "000000"));

        assertEquals("OTP is invalid or expired", ex.getMessage());
    }
}


