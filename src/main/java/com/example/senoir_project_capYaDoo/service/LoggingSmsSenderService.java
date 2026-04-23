package com.example.senoir_project_capYaDoo.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class LoggingSmsSenderService implements SmsSenderService {

    @Override
    public void sendOtp(String phoneNumber, String otpCode) {
        log.info("[SMS-DEV] Sending OTP {} to {}", otpCode, phoneNumber);
    }
}

