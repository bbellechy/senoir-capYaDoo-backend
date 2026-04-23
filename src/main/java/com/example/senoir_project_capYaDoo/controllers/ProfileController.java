package com.example.senoir_project_capYaDoo.controllers;


import com.example.senoir_project_capYaDoo.dto.Profile.ProfileResponse;
import com.example.senoir_project_capYaDoo.dto.Profile.ProfileUpdateRequest;
import com.example.senoir_project_capYaDoo.service.ProfileService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;

    // 🔐 helper ดึง username จาก JWT
    private String getUsername(HttpServletRequest request) {
        String username = (String) request.getAttribute("username");
        if (username == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "JWT is missing or invalid"
            );
        }
        return username;
    }

    @GetMapping
    public ProfileResponse getProfile(HttpServletRequest request) {
        String username = getUsername(request);
        return profileService.getProfileByUsername(username);
    }

    @PutMapping
    public ProfileResponse updateProfile(
            HttpServletRequest request,
            @RequestBody ProfileUpdateRequest updateRequest
    ) {
        String username = getUsername(request);
        return profileService.updateProfileByUsername(username, updateRequest);
    }

    @PatchMapping
    public ProfileResponse patchProfile(
            HttpServletRequest request,
            @RequestBody ProfileUpdateRequest updateRequest
    ) {
        String username = getUsername(request);
        return profileService.updateProfileByUsername(username, updateRequest);
    }
}