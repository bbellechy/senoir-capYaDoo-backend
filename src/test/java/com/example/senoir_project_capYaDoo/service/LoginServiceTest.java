package com.example.senoir_project_capYaDoo.service;

import com.example.senoir_project_capYaDoo.common.InvalidCredentialsException;
import com.example.senoir_project_capYaDoo.dto.login.LoginResponseDto;
import com.example.senoir_project_capYaDoo.entity.UsersEntity;
import com.example.senoir_project_capYaDoo.repository.UserRepository;
import com.example.senoir_project_capYaDoo.util.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoginServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private LoginService loginService;

    private UsersEntity testUser;
    private String testUsername;
    private String testPassword;
    private String hashedPassword;
    private String testToken;

    @BeforeEach
    void setUp() {
        testUsername = "testuser";
        testPassword = "password123";
        hashedPassword = "$2a$10$hashedpassword";
        testToken = "test-jwt-token";

        testUser = new UsersEntity();
        testUser.setId(UUID.randomUUID());
        testUser.setUsername(testUsername);
        testUser.setFullName("Test User");
        testUser.setPassword(hashedPassword);
    }

    @Test
    void testLogin_Success() {
        // Given
        when(userRepository.findByUsername(testUsername.toLowerCase())).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches(testPassword, hashedPassword)).thenReturn(true);
        when(jwtUtil.generateToken(testUsername)).thenReturn(testToken);

        // When
        LoginResponseDto response = loginService.login(testUsername, testPassword);

        // Then
        assertNotNull(response);
        assertEquals(testToken, response.getToken());
        verify(userRepository).findByUsername(testUsername.toLowerCase());
        verify(passwordEncoder).matches(testPassword, hashedPassword);
        verify(jwtUtil).generateToken(testUsername);
    }

    @Test
    void testLogin_UserNotFound() {
        // Given
        when(userRepository.findByUsername(testUsername.toLowerCase())).thenReturn(Optional.empty());

        // When & Then
        assertThrows(InvalidCredentialsException.class, () -> {
            loginService.login(testUsername, testPassword);
        });

        verify(userRepository).findByUsername(testUsername.toLowerCase());
        verify(passwordEncoder, never()).matches(anyString(), anyString());
        verify(jwtUtil, never()).generateToken(anyString());
    }

    @Test
    void testLogin_WrongPassword() {
        // Given
        when(userRepository.findByUsername(testUsername.toLowerCase())).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches(testPassword, hashedPassword)).thenReturn(false);

        // When & Then
        assertThrows(InvalidCredentialsException.class, () -> {
            loginService.login(testUsername, testPassword);
        });

        verify(userRepository).findByUsername(testUsername.toLowerCase());
        verify(passwordEncoder).matches(testPassword, hashedPassword);
        verify(jwtUtil, never()).generateToken(anyString());
    }

    @Test
    void testLogin_UsernameCaseInsensitive() {
        // Given
        String upperCaseUsername = "TESTUSER";
        when(userRepository.findByUsername(upperCaseUsername.toLowerCase())).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches(testPassword, hashedPassword)).thenReturn(true);
        when(jwtUtil.generateToken(testUser.getUsername())).thenReturn(testToken);

        // When
        LoginResponseDto response = loginService.login(upperCaseUsername, testPassword);

        // Then
        assertNotNull(response);
        assertEquals(testToken, response.getToken());
        verify(userRepository).findByUsername(upperCaseUsername.toLowerCase());
    }
}

