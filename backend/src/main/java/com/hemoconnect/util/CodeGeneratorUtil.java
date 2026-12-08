package com.hemoconnect.util;

import java.security.SecureRandom;
import java.time.Year;

public final class CodeGeneratorUtil {

    private static final String ALPHANUM = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private CodeGeneratorUtil() {}

    public static String generateCode(String prefix) {
        int year = Year.now().getValue();
        String suffix = randomAlphaNum(6);
        return String.format("%s-%d-%s", prefix, year, suffix);
    }

    public static String generateQrToken() {
        return "QR-DNR-" + randomAlphaNum(12);
    }

    private static String randomAlphaNum(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(ALPHANUM.charAt(RANDOM.nextInt(ALPHANUM.length())));
        }
        return sb.toString();
    }
}
