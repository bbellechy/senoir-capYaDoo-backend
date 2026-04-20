package com.example.senoir_project_capYaDoo.service;

import com.example.senoir_project_capYaDoo.entity.UsersEntity;
import com.example.senoir_project_capYaDoo.repository.UserRepository;
import com.example.senoir_project_capYaDoo.util.PhoneNumberUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class ForgotPasswordService {

    private static final int MAX_OTP_ATTEMPTS = 5;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final SmsSenderService smsSenderService;

    @Value("${otp.ttl-minutes:5}")
    private long otpTtlMinutes;

    @Value("${otp.reset-token-ttl-minutes:10}")
    private long resetTokenTtlMinutes;

    private final SecureRandom secureRandom = new SecureRandom();
    private final Map<String, OtpRecord> otpStore = new ConcurrentHashMap<>();
    private final Map<String, ResetTokenRecord> resetTokenStore = new ConcurrentHashMap<>();

    public void requestOtp(String rawPhoneNumber) {
        String phoneNumber = PhoneNumberUtil.normalizeThaiPhoneNumber(rawPhoneNumber);

        userRepository.findByPhoneNumber(phoneNumber)
                .orElseThrow(() -> new IllegalArgumentException("Phone number is not registered"));

        String otpCode = String.format("%06d", secureRandom.nextInt(1_000_000));
        otpStore.put(phoneNumber, new OtpRecord(otpCode, LocalDateTime.now().plusMinutes(otpTtlMinutes), 0));
        smsSenderService.sendOtp(phoneNumber, otpCode);
    }

    public String verifyOtp(String rawPhoneNumber, String otpCode) {
        String phoneNumber = PhoneNumberUtil.normalizeThaiPhoneNumber(rawPhoneNumber);
        OtpRecord otpRecord = otpStore.get(phoneNumber);

        if (otpRecord == null || LocalDateTime.now().isAfter(otpRecord.expiredAt())) {
            otpStore.remove(phoneNumber);
            throw new IllegalArgumentException("OTP is invalid or expired");
        }

        if (!otpRecord.otpCode().equals(otpCode)) {
            int nextAttemptCount = otpRecord.attemptCount() + 1;
            if (nextAttemptCount >= MAX_OTP_ATTEMPTS) {
                otpStore.remove(phoneNumber);
            } else {
                otpStore.put(phoneNumber, new OtpRecord(otpRecord.otpCode(), otpRecord.expiredAt(), nextAttemptCount));
            }
            throw new IllegalArgumentException("OTP is invalid or expired");
        }

        otpStore.remove(phoneNumber);
        String resetToken = UUID.randomUUID().toString();
        resetTokenStore.put(resetToken, new ResetTokenRecord(phoneNumber, LocalDateTime.now().plusMinutes(resetTokenTtlMinutes)));
        return resetToken;
    }

    public void resetPassword(String resetToken, String newPassword, String confirmNewPassword) {
        if (!newPassword.equals(confirmNewPassword)) {
            throw new IllegalArgumentException("New password and confirm password do not match");
        }

        ResetTokenRecord tokenRecord = resetTokenStore.get(resetToken);
        if (tokenRecord == null || LocalDateTime.now().isAfter(tokenRecord.expiredAt())) {
            resetTokenStore.remove(resetToken);
            throw new IllegalArgumentException("Reset token is invalid or expired");
        }

        UsersEntity user = userRepository.findByPhoneNumber(tokenRecord.phoneNumber())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (passwordEncoder.matches(newPassword, user.getPassword())) {
            throw new IllegalArgumentException("New password must be different from old password");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        resetTokenStore.remove(resetToken);
    }

    private record OtpRecord(String otpCode, LocalDateTime expiredAt, int attemptCount) {
    }

    private record ResetTokenRecord(String phoneNumber, LocalDateTime expiredAt) {
    }
}

