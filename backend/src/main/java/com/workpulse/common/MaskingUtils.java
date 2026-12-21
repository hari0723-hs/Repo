package com.workpulse.common;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;

public final class MaskingUtils {
    private MaskingUtils() {}

    public static String maskAccount(String raw) {
        if (raw == null || raw.isBlank()) return "";
        String clean = raw.replaceAll("\\s+", "");
        if (clean.length() <= 4) return "XXXX";
        return "X".repeat(clean.length() - 4) + clean.substring(clean.length() - 4);
    }

    public static String maskAadhaar(String raw) {
        if (raw == null || raw.isBlank()) return "";
        String digits = raw.replaceAll("\\D", "");
        if (digits.length() < 4) return "XXXX-XXXX-XXXX";
        return "XXXX-XXXX-" + digits.substring(digits.length() - 4);
    }

    public static String maskPan(String raw) {
        if (raw == null || raw.isBlank()) return "";
        String clean = raw.trim().toUpperCase();
        if (clean.length() < 4) return "XXXXX";
        return "XXXXX" + clean.substring(clean.length() - 4);
    }

    public static String sha256(String value) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest((value == null ? "" : value).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (Exception e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }

    public static BigDecimal bd(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    public static BigDecimal round(BigDecimal value, int scale, String mode) {
        BigDecimal v = bd(value);
        RoundingMode rm = switch (mode == null ? "NEAREST" : mode.toUpperCase()) {
            case "UP", "CEILING" -> RoundingMode.CEILING;
            case "DOWN", "FLOOR" -> RoundingMode.FLOOR;
            case "OFF" -> RoundingMode.UNNECESSARY;
            default -> RoundingMode.HALF_UP;
        };
        if ("OFF".equalsIgnoreCase(mode)) {
            return v.setScale(scale, RoundingMode.HALF_UP);
        }
        return v.setScale(scale, rm);
    }

    public static String decStr(BigDecimal value) {
        return bd(value).setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}
