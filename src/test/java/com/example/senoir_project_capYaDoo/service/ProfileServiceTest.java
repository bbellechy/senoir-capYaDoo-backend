package com.example.senoir_project_capYaDoo.service;

import com.example.senoir_project_capYaDoo.dto.Profile.ProfileResponse;
import com.example.senoir_project_capYaDoo.entity.UsersEntity;
import com.example.senoir_project_capYaDoo.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProfileServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ProfileService profileService;

    private UsersEntity testUser;
    private String testUsername;

    @BeforeEach
    void setUp() {
        testUsername = "testuser";
        testUser = new UsersEntity();
        testUser.setId(UUID.randomUUID());
        testUser.setUsername(testUsername);
        testUser.setFullName("Test User");
        testUser.setPhoneNumber("+66812345678");
    }

    @Test
    void testGetProfileByUsername_Success() {
        // Given
        when(userRepository.findByUsername(testUsername)).thenReturn(Optional.of(testUser));

        // When
        ProfileResponse response = profileService.getProfileByUsername(testUsername);

        // Then
        assertNotNull(response);
        assertEquals(testUser.getId(), response.getId());
        assertEquals(testUser.getUsername(), response.getUsername());
        assertEquals(testUser.getFullName(), response.getFullName());
        assertEquals(testUser.getPhoneNumber(), response.getPhoneNumber());
        verify(userRepository).findByUsername(testUsername);
    }

    @Test
    void testGetProfileByUsername_UserNotFound() {
        // Given
        when(userRepository.findByUsername(testUsername)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            profileService.getProfileByUsername(testUsername);
        });

        assertEquals("User not found", exception.getMessage());
        verify(userRepository).findByUsername(testUsername);
    }
}

