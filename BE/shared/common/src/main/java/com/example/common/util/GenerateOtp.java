package com.example.common.util;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.Base64;

@Component
@RequiredArgsConstructor
public class GenerateOtp {

    private static final long OTP_EXPIRY_MS = 5 * 60 * 1000L;
    private static final int OTP_MIN = 100_000;
    private static final int OTP_MAX = 999_999;

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    public int generateOtp() {
        return SECURE_RANDOM.nextInt(OTP_MAX - OTP_MIN + 1) + OTP_MIN;
    }

    // Token chung minh nguoi goi change-password chinh la nguoi vua verify-otp thanh cong
    // (xem ForgotPassword.resetToken) - 32 byte ngau nhien, khong the doan duoc.
    public String generateResetToken() {
        byte[] bytes = new byte[32];
        SECURE_RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

}
