
package com.admission.util;

import java.nio.charset.StandardCharsets;
import java.math.BigDecimal;
import java.util.regex.Pattern;

public class InputValidator {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile(
                    "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
            );

    private static final Pattern MOBILE_PATTERN =
            Pattern.compile("^[0-9]{10,15}$");

    private InputValidator() {
    }

    // Check Empty or Null
    public static boolean isNotEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }

    // Validate Name (English and Hindi)
    public static boolean isValidName(String name) {

        if (!isNotEmpty(name)) {
            return false;
        }

        String value = name.trim();

        if (value.codePointCount(0, value.length()) > 100) {
            return false;
        }

        if (!Character.isLetter(value.codePointAt(0))) {
            return false;
        }

        return value.matches(
                "^[\\p{L}\\p{M}]+([ '\\u2019-][\\p{L}\\p{M}]+)*$"
        );
    }

    // Validate Email
    public static boolean isValidEmail(String email) {

        if (!isNotEmpty(email)) {
            return false;
        }

        String value = email.trim();

        return value.length() <= 100
                && EMAIL_PATTERN.matcher(value).matches();
    }

    // Validate Mobile
    public static boolean isValidMobile(String mobile) {

        if (!isNotEmpty(mobile)) {
            return false;
        }

        return MOBILE_PATTERN.matcher(mobile.trim()).matches();
    }

    // Validate Password
    public static boolean isValidPassword(String password) {

        if (password == null) {
            return false;
        }

        int byteLength = password.getBytes(
                StandardCharsets.UTF_8
        ).length;

        return byteLength >= 8 && byteLength <= 72;
    }

    // Validate ID (String)
    public static boolean isValidId(String id) {

        if (!isNotEmpty(id)) {
            return false;
        }

        try {
            return Integer.parseInt(id.trim()) > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    // Validate ID (int)
    public static boolean isValidId(int id) {
        return id > 0;
    }

    // Validate Fees (String)
    public static boolean isValidFees(String fees) {

        if (!isNotEmpty(fees)) {
            return false;
        }

        try {
            BigDecimal amount = new BigDecimal(fees.trim());

            return amount.compareTo(BigDecimal.ZERO) >= 0;

        } catch (NumberFormatException e) {
            return false;
        }
    }

    // Validate Fees (double)
    public static boolean isValidFees(double fees) {

        return Double.isFinite(fees) && fees >= 0;
    }
}
