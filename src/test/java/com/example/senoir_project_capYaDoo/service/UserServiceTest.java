package com.example.senoir_project_capYaDoo.service;

import com.example.senoir_project_capYaDoo.common.UsernameAlreadyExistsException;
import com.example.senoir_project_capYaDoo.entity.UsersEntity;
import com.example.senoir_project_capYaDoo.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private String testUsername;
    private String testFullName;
    private String testPassword;

    @BeforeEach
    void setUp() {
        testUsername = "testuser";
        testFullName = "Test User";
        testPassword = "password123";
    }

    @Test
    void testRegister_Success() {
        // Given
        when(userRepository.existsByUsername(testUsername)).thenReturn(false);
        when(userRepository.save(any(UsersEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        userService.register(testUsername, testFullName, testPassword);

        // Then
        ArgumentCaptor<UsersEntity> userCaptor = ArgumentCaptor.forClass(UsersEntity.class);
        verify(userRepository).existsByUsername(testUsername);
        verify(userRepository).save(userCaptor.capture());

        UsersEntity savedUser = userCaptor.getValue();
        assertEquals(testUsername, savedUser.getUsername());
        assertEquals(testFullName, savedUser.getFullName());
        assertNotNull(savedUser.getPassword());
        assertNotEquals(testPassword, savedUser.getPassword()); // Should be hashed
    }

    @Test
    void testRegister_UsernameAlreadyExists() {
        // Given
        when(userRepository.existsByUsername(testUsername)).thenReturn(true);

        // When & Then
        assertThrows(UsernameAlreadyExistsException.class, () -> {
            userService.register(testUsername, testFullName, testPassword);
        });

        verify(userRepository).existsByUsername(testUsername);
        verify(userRepository, never()).save(any(UsersEntity.class));
    }

    @Test
    void testRegister_PasswordHashed() {
        // Given
        when(userRepository.existsByUsername(testUsername)).thenReturn(false);
        when(userRepository.save(any(UsersEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        userService.register(testUsername, testFullName, testPassword);

        // Then
        ArgumentCaptor<UsersEntity> userCaptor = ArgumentCaptor.forClass(UsersEntity.class);
        verify(userRepository).save(userCaptor.capture());

        UsersEntity savedUser = userCaptor.getValue();
        String savedPassword = savedUser.getPassword();
        assertNotNull(savedPassword);
        assertTrue(savedPassword.startsWith("$2a$") || savedPassword.startsWith("$2b$")); // BCrypt hash format
    }
}

