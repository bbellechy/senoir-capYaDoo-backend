package com.example.senoir_project_capYaDoo.service;

import com.example.senoir_project_capYaDoo.common.BadRequestException;
import com.example.senoir_project_capYaDoo.entity.UsersEntity;
import com.example.senoir_project_capYaDoo.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ChangePasswordServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private ChangePasswordService changePasswordService;

    private UsersEntity testUser;
    private String testUsername;
    private String oldPassword;
    private String newPassword;
    private String hashedOldPassword;
    private String hashedNewPassword;

    @BeforeEach
    void setUp() {
        testUsername = "testuser";
        oldPassword = "oldPassword123";
        newPassword = "newPassword123";
        hashedOldPassword = "$2a$10$hashedoldpassword";
        hashedNewPassword = "$2a$10$hashednewpassword";

        testUser = new UsersEntity();
        testUser.setId(UUID.randomUUID());
        testUser.setUsername(testUsername);
        testUser.setPassword(hashedOldPassword);

        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn(testUsername);
    }

    @Test
    void testChangePassword_Success() {
        // Given
        when(userRepository.findByUsername(testUsername)).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches(oldPassword, hashedOldPassword)).thenReturn(true);
        when(passwordEncoder.matches(newPassword, hashedOldPassword)).thenReturn(false);
        when(passwordEncoder.encode(newPassword)).thenReturn(hashedNewPassword);
        when(userRepository.save(any(UsersEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        changePasswordService.changePassword(oldPassword, newPassword, newPassword);

        // Then
        ArgumentCaptor<UsersEntity> userCaptor = ArgumentCaptor.forClass(UsersEntity.class);
        verify(userRepository).findByUsername(testUsername);
        verify(passwordEncoder).matches(oldPassword, hashedOldPassword);
        verify(passwordEncoder).matches(newPassword, hashedOldPassword);
        verify(passwordEncoder).encode(newPassword);
        verify(userRepository).save(userCaptor.capture());
        assertEquals(hashedNewPassword, userCaptor.getValue().getPassword());
    }

    @Test
    void testChangePassword_UserNotFound() {
        // Given
        when(userRepository.findByUsername(testUsername)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            changePasswordService.changePassword(oldPassword, newPassword, newPassword);
        });

        assertEquals("User not found", exception.getMessage());
        verify(userRepository).findByUsername(testUsername);
        verify(passwordEncoder, never()).matches(anyString(), anyString());
        verify(userRepository, never()).save(any(UsersEntity.class));
    }

    @Test
    void testChangePassword_WrongOldPassword() {
        // Given
        when(userRepository.findByUsername(testUsername)).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches(oldPassword, hashedOldPassword)).thenReturn(false);

        // When & Then
        BadRequestException exception = assertThrows(BadRequestException.class, () -> {
            changePasswordService.changePassword(oldPassword, newPassword, newPassword);
        });

        assertEquals("Old password is incorrect", exception.getMessage());
        verify(userRepository).findByUsername(testUsername);
        verify(passwordEncoder).matches(oldPassword, hashedOldPassword);
        verify(userRepository, never()).save(any(UsersEntity.class));
    }

    @Test
    void testChangePassword_NewPasswordSameAsOld() {
        // Given
        when(userRepository.findByUsername(testUsername)).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches(oldPassword, hashedOldPassword)).thenReturn(true);
        when(passwordEncoder.matches(newPassword, hashedOldPassword)).thenReturn(true);

        // When & Then
        BadRequestException exception = assertThrows(BadRequestException.class, () -> {
            changePasswordService.changePassword(oldPassword, newPassword, newPassword);
        });

        assertEquals("New password must be different from old password", exception.getMessage());
        verify(userRepository).findByUsername(testUsername);
        verify(passwordEncoder).matches(oldPassword, hashedOldPassword);
        verify(passwordEncoder).matches(newPassword, hashedOldPassword);
        verify(userRepository, never()).save(any(UsersEntity.class));
    }
}

