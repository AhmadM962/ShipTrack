package com.skyroute.shiptrack.auth;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

import com.skyroute.shiptrack.util.Constants;

/**
 * Admin-configurable password strength and lockout policy.
 *
 * <p><b>Quality principle (Ch. 2 — Software Diversity / parameter-driven
 * design):</b> none of these thresholds is a hard-coded magic number in
 * the auth flow.  When the admin tightens or loosens the policy from the
 * Admin menu, this object is saved to {@code data/policy.cfg} and
 * re-loaded on next start.
 *
 * <p>This file is exactly what the brief lists for the System Admin:
 * <ul>
 *   <li>Minimum number of characters</li>
 *   <li>Minimum number of uppercase letters</li>
 *   <li>Minimum number of lowercase letters</li>
 *   <li>Minimum number of digits</li>
 *   <li>Minimum number of special characters</li>
 *   <li>Maximum number of login attempts</li>
 * </ul>
 */
public class PasswordPolicy {

    private int minLength;
    private int minUppercase;
    private int minLowercase;
    private int minDigits;
    private int minSpecial;
    private int maxLoginAttempts;

    /** Default constructor uses the safe defaults from Constants. */
    public PasswordPolicy() {
        this.minLength        = Constants.DEFAULT_MIN_LENGTH;
        this.minUppercase     = Constants.DEFAULT_MIN_UPPER;
        this.minLowercase     = Constants.DEFAULT_MIN_LOWER;
        this.minDigits        = Constants.DEFAULT_MIN_DIGIT;
        this.minSpecial       = Constants.DEFAULT_MIN_SPECIAL;
        this.maxLoginAttempts = Constants.DEFAULT_MAX_ATTEMPTS;
    }

    // ---------- Accessors / mutators -------------------------------------
    public int getMinLength()        { return minLength; }
    public int getMinUppercase()     { return minUppercase; }
    public int getMinLowercase()     { return minLowercase; }
    public int getMinDigits()        { return minDigits; }
    public int getMinSpecial()       { return minSpecial; }
    public int getMaxLoginAttempts() { return maxLoginAttempts; }

    public void setMinLength(int v)        { this.minLength        = clamp(v, 1, 64); }
    public void setMinUppercase(int v)     { this.minUppercase     = clamp(v, 0, 20); }
    public void setMinLowercase(int v)     { this.minLowercase     = clamp(v, 0, 20); }
    public void setMinDigits(int v)        { this.minDigits        = clamp(v, 0, 20); }
    public void setMinSpecial(int v)       { this.minSpecial       = clamp(v, 0, 20); }
    public void setMaxLoginAttempts(int v) { this.maxLoginAttempts = clamp(v, 1, 20); }

    private static int clamp(int v, int lo, int hi) {
        // Quality principle (Ch. 2 — Reliability): silently clamp out-of-
        // range values rather than throw, so an admin typo cannot crash
        // the app or set an absurd policy like "max attempts = -1".
        return Math.max(lo, Math.min(hi, v));
    }

    /**
     * Validate a candidate password against this policy.
     * @return null if the password is acceptable, otherwise a
     *         human-readable explanation of why it was rejected.
     */
    public String describeViolations(char[] password) {
        if (password == null) {
			return "Password is required.";
		}
        
        int upper   = 0;
        int lower   = 0;
        int digit   = 0;
        int special = 0;
        
        for (char c : password) {
            if (Character.isUpperCase(c)) {
				upper++;
			} else if (Character.isLowerCase(c)) {
				lower++;
			} else if (Character.isDigit(c)) {
				digit++;
			} else if (!Character.isWhitespace(c))
			 {
				special++;  // anything not letter/digit/space
			}
        }
        StringBuilder sb = new StringBuilder();
        if (password.length < minLength) {
			sb.append("- Need at least ").append(minLength).append(" characters total.\n");
		}
        if (upper < minUppercase) {
			sb.append("- Need at least ").append(minUppercase).append(" uppercase letter(s).\n");
		}
        if (lower < minLowercase) {
			sb.append("- Need at least ").append(minLowercase).append(" lowercase letter(s).\n");
		}
        if (digit < minDigits) {
			sb.append("- Need at least ").append(minDigits).append(" digit(s).\n");
		}
        if (special < minSpecial) {
			sb.append("- Need at least ").append(minSpecial).append(" special character(s).\n");
		}
        return sb.length() == 0 ? null : sb.toString().trim();
    }

    /** Convenience for tests. */
    public boolean isAcceptable(char[] password) {
        return describeViolations(password) == null;
    }

    // ---------- Persistence ---------------------------------------------

    /** Read the policy from {@code data/policy.cfg}, or return defaults if missing. */
    public static PasswordPolicy loadOrDefault() {
        PasswordPolicy p = new PasswordPolicy();
        Path file = Paths.get(Constants.POLICY_FILE);
        if (!Files.exists(file)) {
			return p;
		}
        try {
            Properties props = new Properties();
            try (var in = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                props.load(in);
            }
            p.minLength        = parse(props, "minLength",        Constants.DEFAULT_MIN_LENGTH);
            p.minUppercase     = parse(props, "minUppercase",     Constants.DEFAULT_MIN_UPPER);
            p.minLowercase     = parse(props, "minLowercase",     Constants.DEFAULT_MIN_LOWER);
            p.minDigits        = parse(props, "minDigits",        Constants.DEFAULT_MIN_DIGIT);
            p.minSpecial       = parse(props, "minSpecial",       Constants.DEFAULT_MIN_SPECIAL);
            p.maxLoginAttempts = parse(props, "maxLoginAttempts", Constants.DEFAULT_MAX_ATTEMPTS);
        } catch (IOException ioe) {
            // Reliability: if the file is unreadable, keep defaults.
            System.err.println("[PasswordPolicy] failed to load: " + ioe.getMessage());
        }
        return p;
    }

    private static int parse(Properties p, String key, int fallback) {
        try {
            return Integer.parseInt(p.getProperty(key, String.valueOf(fallback)));
        } catch (NumberFormatException nfe) {
            return fallback;
        }
    }

    /** Persist the current policy to {@code data/policy.cfg}. */
    public void save() {
        Properties props = new Properties();
        props.setProperty("minLength",        String.valueOf(minLength));
        props.setProperty("minUppercase",     String.valueOf(minUppercase));
        props.setProperty("minLowercase",     String.valueOf(minLowercase));
        props.setProperty("minDigits",        String.valueOf(minDigits));
        props.setProperty("minSpecial",       String.valueOf(minSpecial));
        props.setProperty("maxLoginAttempts", String.valueOf(maxLoginAttempts));
        try {
            Path dir = Paths.get(Constants.DATA_DIR);
            if (!Files.exists(dir)) {
				Files.createDirectories(dir);
			}
            try (var out = Files.newBufferedWriter(Paths.get(Constants.POLICY_FILE),
                    StandardCharsets.UTF_8)) {
                props.store(out, "ShipTrack password policy");
            }
        } catch (IOException ioe) {
            System.err.println("[PasswordPolicy] failed to save: " + ioe.getMessage());
        }
    }

    @Override
    public String toString() {
        return String.format("PasswordPolicy(len>=%d, upper>=%d, lower>=%d, digit>=%d, special>=%d, attempts<=%d)",
                minLength, minUppercase, minLowercase, minDigits, minSpecial, maxLoginAttempts);
    }
}
