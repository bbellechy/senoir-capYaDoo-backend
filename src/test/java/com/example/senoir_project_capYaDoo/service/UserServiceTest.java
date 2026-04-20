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
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Mock
    private PasswordEncoder passwordEncoder;

    private String testUsername;
    private String testFullName;
    private String testPassword;
    private String testPhoneNumber;

    @BeforeEach
    void setUp() {
        testUsername = "testuser";
        testFullName = "Test User";
        testPassword = "password123";
        testPhoneNumber = "0812345678";
    }

    @Test
    void testRegister_Success() {
        // Given
        when(userRepository.existsByUsername(testUsername)).thenReturn(false);
        when(userRepository.existsByPhoneNumber("+66812345678")).thenReturn(false);
        when(passwordEncoder.encode(testPassword)).thenReturn("hashed-password");
        when(userRepository.save(any(UsersEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        userService.register(testUsername, testFullName, testPhoneNumber, testPassword);

        // Then
        ArgumentCaptor<UsersEntity> userCaptor = ArgumentCaptor.forClass(UsersEntity.class);
        verify(userRepository).existsByUsername(testUsername);
        verify(userRepository).existsByPhoneNumber("+66812345678");
        verify(userRepository).save(userCaptor.capture());

        UsersEntity savedUser = userCaptor.getValue();
        assertEquals(testUsername, savedUser.getUsername());
        assertEquals(testFullName, savedUser.getFullName());
        assertEquals("+66812345678", savedUser.getPhoneNumber());
        assertNotNull(savedUser.getPassword());
        assertNotEquals(testPassword, savedUser.getPassword());
    }

    @Test
    void testRegister_UsernameAlreadyExists() {
        // Given
        when(userRepository.existsByUsername(testUsername)).thenReturn(true);

        // When & Then
        assertThrows(UsernameAlreadyExistsException.class, () -> {
            userService.register(testUsername, testFullName, testPhoneNumber, testPassword);
        });

        verify(userRepository).existsByUsername(testUsername);
        verify(userRepository, never()).save(any(UsersEntity.class));
    }

    @Test
    void testRegister_PhoneAlreadyExists() {
        when(userRepository.existsByUsername(testUsername)).thenReturn(false);
        when(userRepository.existsByPhoneNumber("+66812345678")).thenReturn(true);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                userService.register(testUsername, testFullName, testPhoneNumber, testPassword)
        );

        assertEquals("Phone number is already registered", ex.getMessage());
        verify(userRepository, never()).save(any(UsersEntity.class));
    }

    @Test
    void testRegister_PasswordHashed() {
        // Given
        when(userRepository.existsByUsername(testUsername)).thenReturn(false);
        when(userRepository.existsByPhoneNumber("+66812345678")).thenReturn(false);
        when(passwordEncoder.encode(testPassword)).thenReturn("$2a$10$hashedpassword");
        when(userRepository.save(any(UsersEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        userService.register(testUsername, testFullName, testPhoneNumber, testPassword);

        // Then
        ArgumentCaptor<UsersEntity> userCaptor = ArgumentCaptor.forClass(UsersEntity.class);
        verify(userRepository).save(userCaptor.capture());

        UsersEntity savedUser = userCaptor.getValue();
        String savedPassword = savedUser.getPassword();
        assertNotNull(savedPassword);
        assertTrue(savedPassword.startsWith("$2a$") || savedPassword.startsWith("$2b$"));
    }
}

