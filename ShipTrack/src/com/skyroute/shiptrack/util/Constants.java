package com.skyroute.shiptrack.util;

/**
 * Application-wide constants.
 *
 * <p>Quality principle (Ch. 2 — Software Diversity): keeping all magic
 * numbers and file paths here means the application's behaviour can be
 * changed by editing one file, not by hunting through the code base. It
 * also makes the code more readable because identifiers carry meaning.
 *
 * <p>Final class with private constructor enforces "pure utility"
 * (cannot be instantiated or extended).
 */
public final class Constants {

    private Constants() {
        // Quality principle (Ch. 2 — Keep It Simple): private ctor
        // signals "this class is not meant to be instantiated".
    }

    // ---------- File paths ------------------------------------------------

    public static final String DATA_DIR        = "data";
    public static final String USERS_FILE      = "data/users.dat";
    public static final String SHIPMENTS_FILE  = "data/shipments.dat";
    public static final String POLICY_FILE     = "data/policy.cfg";
    public static final String AUDIT_LOG       = "data/audit.log";

    // ---------- File-format separators ------------------------------------
    // Pipe is rejected by the InputValidator, so it can never appear inside
    // a field and break our parser.

    public static final String FIELD_SEPARATOR       = "|";
    public static final String FIELD_SEPARATOR_REGEX = "\\|";

    // ---------- Cryptographic parameters (Ch. 7 — store salted hash) -----

    /** PBKDF2 iteration count.  65,536 is the OWASP-recommended minimum. */
    public static final int    PBKDF2_ITERATIONS    = 65_536;
    /** Output length of the derived key, in bits. */
    public static final int    PBKDF2_KEY_LENGTH    = 256;
    /** Salt length in bytes (128 bits is enough to defeat rainbow tables). */
    public static final int    SALT_LENGTH_BYTES    = 16;
    /** Algorithm name as registered with the Java Security API. */
    public static final String PBKDF2_ALGORITHM     = "PBKDF2WithHmacSHA256";

    // ---------- Default password policy (admin can override at runtime) ---

    public static final int DEFAULT_MIN_LENGTH   = 8;
    public static final int DEFAULT_MIN_UPPER    = 1;
    public static final int DEFAULT_MIN_LOWER    = 1;
    public static final int DEFAULT_MIN_DIGIT    = 1;
    public static final int DEFAULT_MIN_SPECIAL  = 1;
    public static final int DEFAULT_MAX_ATTEMPTS = 3;

    // ---------- Bootstrap admin (forced password change on first login) --
    // Defense in Depth (Ch. 2): even the seeded password is hashed; the
    // admin must change it on first login (enforced in AdminMenu).

    public static final String DEFAULT_ADMIN_USERNAME = "admin";
    public static final String DEFAULT_ADMIN_PASSWORD = "Admin@123";
}
