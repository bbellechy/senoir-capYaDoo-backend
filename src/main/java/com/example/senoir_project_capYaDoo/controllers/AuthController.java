package com.example.senoir_project_capYaDoo.controllers;

import com.example.senoir_project_capYaDoo.dto.ChangePassword.ChangePasswordRequestDto;
import com.example.senoir_project_capYaDoo.dto.MessageResponseDto;
import com.example.senoir_project_capYaDoo.dto.login.LoginRequestDto;
import com.example.senoir_project_capYaDoo.dto.login.LoginResponseDto;
import com.example.senoir_project_capYaDoo.dto.register.RegisterRequestDto;
import com.example.senoir_project_capYaDoo.dto.register.RegisterResponseDto;
import com.example.senoir_project_capYaDoo.service.ChangePasswordService;
import com.example.senoir_project_capYaDoo.service.LoginService;
import com.example.senoir_project_capYaDoo.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserService userService;
    private final LoginService loginService;
    private final ChangePasswordService changePasswordService;

    @PostMapping("/register")
    public ResponseEntity<RegisterResponseDto> register(
            @RequestBody RegisterRequestDto request
    ) {

        userService.register(
                request.getUsername(),
                request.getFullName(),
                request.getPassword()
        );

        return ResponseEntity.ok(
                new RegisterResponseDto(
                        "Register success",
                        request.getUsername(),
                        request.getFullName()
                )
        );
    }

    @PostMapping("/login")
    public LoginResponseDto login(@RequestBody LoginRequestDto request) {
        return loginService.login(
                request.getUsername(),
                request.getPassword()
        );
    }

    @PutMapping("/change-password")
    public MessageResponseDto changePassword(
            @RequestBody ChangePasswordRequestDto request
    ) {
        changePasswordService.changePassword(
                request.getOldPassword(),
                request.getNewPassword(),
                request.getConfirmNewPassword()
        );
        return new MessageResponseDto("Password changed successfully");
    }
}
