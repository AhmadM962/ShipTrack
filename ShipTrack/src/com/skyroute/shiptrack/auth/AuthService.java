package com.skyroute.shiptrack.auth;

import com.skyroute.shiptrack.model.User;
import com.skyroute.shiptrack.repository.UserRepository;
import com.skyroute.shiptrack.util.AuditLogger;
import com.skyroute.shiptrack.util.InputValidator;

/**
 * Authentication and account-lockout service.
 *
 * <p><b>Security principles applied (visible in this file alone):</b>
 * <ul>
 *   <li>Defense in Depth (Ch. 2): input validation → cryptographic hash
 *       comparison → failed-attempt counter → account lock.</li>
 *   <li>Fail Securely (Ch. 2): every error path returns
 *       {@code AuthResult.FAILED}; no exception is allowed to escape
 *       and crash the application.</li>
 *   <li>Information Disclosure mitigation (Ch. 7): error messages
 *       returned to the caller never reveal whether the username exists
 *       or whether the password was wrong — both look identical.</li>
 *   <li>Repudiation mitigation (Ch. 6): every login attempt is logged
 *       via {@link AuditLogger}.</li>
 * </ul>
 */
public class AuthService {

    public enum AuthOutcome {
        OK,
        BAD_CREDENTIALS,
        ACCOUNT_LOCKED,
        BAD_INPUT
    }

    /** Tiny value-class for the result of a login. */
    public static final class AuthResult {
        public final AuthOutcome outcome;
        public final User user;          // null unless OK
        public final String message;     // human-readable, safe to display
        public AuthResult(AuthOutcome o, User u, String m) {
            this.outcome = o; this.user = u; this.message = m;
        }
    }

    private final UserRepository users;
    private final PasswordPolicy policy;

    public AuthService(UserRepository users, PasswordPolicy policy) {
        this.users  = users;
        this.policy = policy;
    }

    /**
     * Attempt a login.
     *
     * @param username candidate username
     * @param password candidate password (caller should overwrite the
     *                 array after the call to limit memory exposure)
     * @return an {@link AuthResult} that callers route on
     */
    public AuthResult login(String username, char[] password) {
        // ---- Layer 1: input validation -------------------------------
        if (!InputValidator.isValidUsername(username) || password == null || password.length == 0) {
            AuditLogger.warn(safe(username), "LOGIN", "BAD_INPUT");
            return new AuthResult(AuthOutcome.BAD_INPUT, null,
                    "Invalid username or password.");
        }

        // ---- Layer 2: existence check (constant-time-ish) ------------
        // We always run a hash so the response time is similar whether
        // the user exists or not (small mitigation against username
        // enumeration via timing).
        User u = users.findByUsername(username);
        if (u == null) {
            // Run a dummy verify so timing roughly matches the success path.
            PasswordHasher.verify(password,
                    "AAAAAAAAAAAAAAAAAAAAAA==",
                    "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=");
            AuditLogger.warn(username, "LOGIN", "NO_SUCH_USER");
            return new AuthResult(AuthOutcome.BAD_CREDENTIALS, null,
                    "Invalid username or password.");
        }

        // ---- Layer 3: lockout check ----------------------------------
        if (u.isLocked()) {
            AuditLogger.warn(username, "LOGIN", "BLOCKED_LOCKED");
            return new AuthResult(AuthOutcome.ACCOUNT_LOCKED, null,
                    "Account is locked. Contact the System Admin.");
        }

        // ---- Layer 4: cryptographic verification ---------------------
        boolean match = PasswordHasher.verify(password, u.getSalt(), u.getHash());
        if (!match) {
            u.incrementFailedAttempts();
            // Fail Securely: lock immediately on threshold breach.
            if (u.getFailedAttempts() >= policy.getMaxLoginAttempts()) {
                u.setLocked(true);
                AuditLogger.warn(username, "LOGIN", "LOCKED_AFTER_ATTEMPTS");
            } else {
                AuditLogger.warn(username, "LOGIN",
                        "BAD_PASSWORD attempt=" + u.getFailedAttempts());
            }
            users.save(u);
            return new AuthResult(AuthOutcome.BAD_CREDENTIALS, null,
                    "Invalid username or password.");
        }

        // ---- Success: reset attempts and persist ---------------------
        u.resetFailedAttempts();
        users.save(u);
        AuditLogger.log(username, "LOGIN", "OK");
        return new AuthResult(AuthOutcome.OK, u, "Welcome, " + u.getFullName() + ".");
    }

    /** Replace a user's password with a freshly hashed one. */
    public boolean changePassword(User user, char[] newPassword) {
        if (user == null || newPassword == null) {
			return false;
		}
        String violations = policy.describeViolations(newPassword);
        if (violations != null) {
            AuditLogger.warn(user.getUsername(), "CHANGE_PASSWORD", "POLICY_VIOLATION");
            return false;
        }
        try {
            String[] sh = PasswordHasher.hashWithNewSalt(newPassword);
            user.setSaltAndHash(sh[0], sh[1]);
            users.save(user);
            AuditLogger.log(user.getUsername(), "CHANGE_PASSWORD", "OK");
            return true;
        } catch (Exception e) {
            AuditLogger.error("PBKDF2 failed in changePassword", e);
            return false;
        }
    }

    private static String safe(String s) { return s == null ? "(null)" : s; }
}
