package com.example.senoir_project_capYaDoo.service;

public interface SmsSenderService {
    void sendOtp(String phoneNumber, String otpCode);
}

