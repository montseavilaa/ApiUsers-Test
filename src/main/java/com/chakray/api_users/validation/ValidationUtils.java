package com.chakray.api_users.validation;

public class ValidationUtils {
    // ===== RFC =====
    private static final String RFC_REGEX =
            "^[A-Z&Ñ]{3,4}\\d{6}[A-Z0-9]{3}$";

    public static boolean isValidRfc(String rfc) {
        if (rfc == null) return false;
        return rfc.toUpperCase().matches(RFC_REGEX);
    }

    // ===== Phone =====
    private static final String ANDRES_FORMAT_REGEX =
            "^\\+\\d{1,3}\\s\\d{2}\\s\\d{3}\\s\\d{3}\\s\\d{2}$";

    public static boolean isValidPhone(String phone) {
        if (phone == null) return false;

        String p = phone.trim();

        if (p.startsWith("+")) {
            return p.matches(ANDRES_FORMAT_REGEX);
        }

        String digits = p.replaceAll("\\D", "");
        return digits.length() == 10;
    }
}
