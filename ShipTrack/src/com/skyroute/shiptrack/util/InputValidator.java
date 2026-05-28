package com.skyroute.shiptrack.util;

import java.util.regex.Pattern;

/**
 * Centralised input validation.
 *
 * <p>Security principle (Ch. 6 — Standard Mitigation for Elevation of
 * Privilege): "Input validation".  Doing validation in one place means
 * we cannot forget to apply it on a new code path; calling code only has
 * to ask "is this safe?" and act on the boolean.
 *
 * <p>Defense in Depth (Ch. 2): every public service method ALSO calls
 * these helpers, so even if a UI screen forgets, the service layer
 * catches the bad input.
 */
public final class InputValidator {

    private InputValidator() { /* utility */ }

    /**
     * Allowed username characters: letters, digits, dot, underscore, dash.
     * Disallows '|' (our field separator), whitespace, and control chars.
     */
    private static final Pattern USERNAME_PATTERN =
            Pattern.compile("^[A-Za-z0-9._-]{3,20}$");

    /** Phone numbers: digits, optional leading +, 7-15 digits total. */
    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^\\+?\\d{7,15}$");

    /** ID numbers: 4-15 digits. */
    private static final Pattern ID_PATTERN =
            Pattern.compile("^\\d{4,15}$");

    /** Full name: letters and single spaces, 2-50 characters. */
    private static final Pattern NAME_PATTERN =
            Pattern.compile("^[A-Za-z][A-Za-z ]{1,49}$");

    public static boolean isValidUsername(String s) {
        return s != null && USERNAME_PATTERN.matcher(s).matches();
    }

    public static boolean isValidPhone(String s) {
        return s != null && PHONE_PATTERN.matcher(s).matches();
    }

    public static boolean isValidId(String s) {
        return s != null && ID_PATTERN.matcher(s).matches();
    }

    public static boolean isValidName(String s) {
        return s != null && NAME_PATTERN.matcher(s).matches();
    }

    /**
     * Reject any string containing our field separator or newlines.
     * Used as a last-ditch defence before persisting data.
     */
    public static boolean isStorageSafe(String s) {
        if (s == null) {
			return false;
		}
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '|' || c == '\n' || c == '\r' || c < 0x20) {
				return false;
			}
        }
        return true;
    }

    /** Convenience: true if all of the values are storage-safe. */
    public static boolean allStorageSafe(String... values) {
        for (String v : values) {
            if (!isStorageSafe(v)) {
				return false;
			}
        }
        return true;
    }
}
