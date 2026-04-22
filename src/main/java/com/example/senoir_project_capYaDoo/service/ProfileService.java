package com.example.senoir_project_capYaDoo.service;

import com.example.senoir_project_capYaDoo.dto.Profile.ProfileResponse;
import com.example.senoir_project_capYaDoo.dto.Profile.ProfileUpdateRequest;
import com.example.senoir_project_capYaDoo.entity.UsersEntity;
import com.example.senoir_project_capYaDoo.repository.UserRepository;
import com.example.senoir_project_capYaDoo.util.PhoneNumberUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final UserRepository userRepository;

    public ProfileResponse getProfileByUsername(String username) {

        UsersEntity user = userRepository
                .findByUsername(username)
                .orElseThrow(() ->
                        new RuntimeException("User not found")
                );

        return new ProfileResponse(
                user.getId(),
                user.getUsername(),
                user.getFullName(),
                user.getPhoneNumber()
        );
    }

    public ProfileResponse updateProfileByUsername(String currentUsername, ProfileUpdateRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Profile update request is required");
        }

        UsersEntity currentUser = userRepository
                .findByUsername(currentUsername)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (request.getUsername() != null) {
            if (request.getUsername().isBlank()) {
                throw new IllegalArgumentException("Username is required");
            }

            if (!request.getUsername().equals(currentUser.getUsername())) {
                userRepository.findByUsername(request.getUsername())
                        .ifPresent(user -> {
                            if (!user.getId().equals(currentUser.getId())) {
                                throw new IllegalArgumentException("Username is already used");
                            }
                        });
                currentUser.setUsername(request.getUsername());
            }
        }

        if (request.getFullName() != null) {
            if (request.getFullName().isBlank()) {
                throw new IllegalArgumentException("Full name is required");
            }
            currentUser.setFullName(request.getFullName());
        }

        if (request.getPhoneNumber() != null) {
            if (request.getPhoneNumber().isBlank()) {
                throw new IllegalArgumentException("Phone number is required");
            }

            String normalizedPhoneNumber = PhoneNumberUtil.normalizeThaiPhoneNumber(request.getPhoneNumber());
            String currentPhoneNumber = currentUser.getPhoneNumber();
            boolean sameAsCurrentStored = normalizedPhoneNumber.equals(currentPhoneNumber);
            boolean sameAsCurrentNormalized = false;
            if (currentPhoneNumber != null && !currentPhoneNumber.isBlank()) {
                try {
                    String normalizedCurrentPhoneNumber = PhoneNumberUtil.normalizeThaiPhoneNumber(currentPhoneNumber);
                    sameAsCurrentNormalized = normalizedPhoneNumber.equals(normalizedCurrentPhoneNumber);
                } catch (IllegalArgumentException ignored) {
                    // Keep backward compatibility for legacy data that may not be normalized.
                }
            }

            if (!sameAsCurrentStored && !sameAsCurrentNormalized) {
                userRepository.findByPhoneNumber(normalizedPhoneNumber)
                        .ifPresent(user -> {
                            if (!user.getId().equals(currentUser.getId())) {
                                throw new IllegalArgumentException("Phone number is already used");
                            }
                        });
                currentUser.setPhoneNumber(normalizedPhoneNumber);
            }
        }

        UsersEntity savedUser = userRepository.save(currentUser);
        return new ProfileResponse(
                savedUser.getId(),
                savedUser.getUsername(),
                savedUser.getFullName(),
                savedUser.getPhoneNumber()
        );
    }
}