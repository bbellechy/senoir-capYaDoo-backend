package com.example.senoir_project_capYaDoo.service;

import com.example.senoir_project_capYaDoo.dto.Profile.ProfileResponse;
import com.example.senoir_project_capYaDoo.dto.Profile.ProfileUpdateRequest;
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
import static org.mockito.ArgumentMatchers.any;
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

    @Test
    void testUpdateProfileByUsername_Success() {
        ProfileUpdateRequest request = new ProfileUpdateRequest();
        request.setUsername("updateduser");
        request.setFullName("Updated User");
        request.setPhoneNumber("0811111111");

        when(userRepository.findByUsername(testUsername)).thenReturn(Optional.of(testUser));
        when(userRepository.findByUsername("updateduser")).thenReturn(Optional.empty());
        when(userRepository.findByPhoneNumber("+66811111111")).thenReturn(Optional.empty());
        when(userRepository.save(any(UsersEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ProfileResponse response = profileService.updateProfileByUsername(testUsername, request);

        assertEquals("updateduser", response.getUsername());
        assertEquals("Updated User", response.getFullName());
        assertEquals("+66811111111", response.getPhoneNumber());
        verify(userRepository).save(testUser);
    }

    @Test
    void testUpdateProfileByUsername_DuplicatePhoneNumber() {
        ProfileUpdateRequest request = new ProfileUpdateRequest();
        request.setUsername("updateduser");
        request.setFullName("Updated User");
        request.setPhoneNumber("0811111111");

        UsersEntity anotherUser = new UsersEntity();
        anotherUser.setId(UUID.randomUUID());
        anotherUser.setUsername("another");
        anotherUser.setPhoneNumber("+66811111111");

        when(userRepository.findByUsername(testUsername)).thenReturn(Optional.of(testUser));
        when(userRepository.findByUsername("updateduser")).thenReturn(Optional.empty());
        when(userRepository.findByPhoneNumber("+66811111111")).thenReturn(Optional.of(anotherUser));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> profileService.updateProfileByUsername(testUsername, request));

        assertEquals("Phone number is already used", exception.getMessage());
        verify(userRepository, never()).save(any(UsersEntity.class));
    }

    @Test
    void testUpdateProfileByUsername_PartialUpdateFullNameOnly() {
        ProfileUpdateRequest request = new ProfileUpdateRequest();
        request.setFullName("Renamed User");

        when(userRepository.findByUsername(testUsername)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(UsersEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ProfileResponse response = profileService.updateProfileByUsername(testUsername, request);

        assertEquals(testUsername, response.getUsername());
        assertEquals("Renamed User", response.getFullName());
        assertEquals("+66812345678", response.getPhoneNumber());
        verify(userRepository, never()).findByPhoneNumber(any());
        verify(userRepository).save(testUser);
    }

    @Test
    void testUpdateProfileByUsername_PartialUpdatePhoneOnly() {
        ProfileUpdateRequest request = new ProfileUpdateRequest();
        request.setPhoneNumber("0810000000");

        when(userRepository.findByUsername(testUsername)).thenReturn(Optional.of(testUser));
        when(userRepository.findByPhoneNumber("+66810000000")).thenReturn(Optional.empty());
        when(userRepository.save(any(UsersEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ProfileResponse response = profileService.updateProfileByUsername(testUsername, request);

        assertEquals(testUsername, response.getUsername());
        assertEquals("Test User", response.getFullName());
        assertEquals("+66810000000", response.getPhoneNumber());
        verify(userRepository).findByPhoneNumber("+66810000000");
        verify(userRepository).save(testUser);
    }

    @Test
    void testUpdateProfileByUsername_SamePhoneDifferentFormat_ShouldNotCheckDuplicate() {
        testUser.setPhoneNumber("0812345678");

        ProfileUpdateRequest request = new ProfileUpdateRequest();
        request.setFullName("Updated User");
        request.setPhoneNumber("+66812345678");

        when(userRepository.findByUsername(testUsername)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(UsersEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ProfileResponse response = profileService.updateProfileByUsername(testUsername, request);

        assertEquals(testUsername, response.getUsername());
        assertEquals("Updated User", response.getFullName());
        assertEquals("0812345678", response.getPhoneNumber());
        verify(userRepository, never()).findByPhoneNumber(any());
        verify(userRepository).save(testUser);
    }
}

