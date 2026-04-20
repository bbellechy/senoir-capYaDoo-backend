package com.example.senoir_project_capYaDoo.service;

import com.example.senoir_project_capYaDoo.dto.Profile.ProfileResponse;
import com.example.senoir_project_capYaDoo.entity.UsersEntity;
import com.example.senoir_project_capYaDoo.repository.UserRepository;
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
}