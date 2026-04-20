package com.example.senoir_project_capYaDoo.util;

public final class PhoneNumberUtil {

    private PhoneNumberUtil() {
    }

    public static String normalizeThaiPhoneNumber(String rawPhoneNumber) {
        if (rawPhoneNumber == null) {
            throw new IllegalArgumentException("Phone number is required");
        }

        String cleaned = rawPhoneNumber.replaceAll("[\\s-]", "");

        if (cleaned.matches("^0\\d{9}$")) {
            return "+66" + cleaned.substring(1);
        }

        if (cleaned.matches("^\\+66\\d{9}$")) {
            return cleaned;
        }

        throw new IllegalArgumentException("Invalid Thai phone number format");
    }
}

