package com.example.senoir_project_capYaDoo.controllers;

import com.example.senoir_project_capYaDoo.dto.ChangePassword.ChangePasswordRequestDto;
import com.example.senoir_project_capYaDoo.dto.ForgotPassword.RequestOtpRequestDto;
import com.example.senoir_project_capYaDoo.dto.ForgotPassword.ResetPasswordRequestDto;
import com.example.senoir_project_capYaDoo.dto.ForgotPassword.VerifyOtpRequestDto;
import com.example.senoir_project_capYaDoo.dto.ForgotPassword.VerifyOtpResponseDto;
import com.example.senoir_project_capYaDoo.dto.MessageResponseDto;
import com.example.senoir_project_capYaDoo.dto.login.LoginRequestDto;
import com.example.senoir_project_capYaDoo.dto.login.LoginResponseDto;
import com.example.senoir_project_capYaDoo.dto.register.RegisterRequestDto;
import com.example.senoir_project_capYaDoo.dto.register.RegisterResponseDto;
import com.example.senoir_project_capYaDoo.service.ChangePasswordService;
import com.example.senoir_project_capYaDoo.service.ForgotPasswordService;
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
    private final ForgotPasswordService forgotPasswordService;

    @PostMapping("/register")
    public ResponseEntity<RegisterResponseDto> register(
            @RequestBody RegisterRequestDto request
    ) {

        userService.register(
                request.getUsername(),
                request.getFullName(),
                request.getPhoneNumber(),
                request.getPassword()
        );

        return ResponseEntity.ok(
                new RegisterResponseDto(
                        "Register success",
                        request.getUsername(),
                        request.getFullName(),
                        request.getPhoneNumber()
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

    @PostMapping("/forgot-password/request-otp")
    public MessageResponseDto requestForgotPasswordOtp(@RequestBody RequestOtpRequestDto request) {
        forgotPasswordService.requestOtp(request.getPhoneNumber());
        return new MessageResponseDto("OTP sent successfully");
    }

    @PostMapping("/forgot-password/verify-otp")
    public VerifyOtpResponseDto verifyForgotPasswordOtp(@RequestBody VerifyOtpRequestDto request) {
        String resetToken = forgotPasswordService.verifyOtp(request.getPhoneNumber(), request.getOtpCode());
        return new VerifyOtpResponseDto("OTP verified successfully", resetToken);
    }

    @PostMapping("/forgot-password/reset-password")
    public MessageResponseDto forgotPasswordReset(@RequestBody ResetPasswordRequestDto request) {
        forgotPasswordService.resetPassword(
                request.getResetToken(),
                request.getNewPassword(),
                request.getConfirmNewPassword()
        );
        return new MessageResponseDto("Password reset successfully");
    }
}
