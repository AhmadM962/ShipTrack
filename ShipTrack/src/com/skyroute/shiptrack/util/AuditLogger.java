package com.skyroute.shiptrack.util;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Append-only security audit log.
 *
 * <p>Security principle (Ch. 6 — Standard Mitigation for Repudiation):
 * "Secure logging and auditing".  Every security-relevant event (login,
 * lock-out, account creation, role change, password change) is appended
 * here so that later we can answer "who did what and when?".
 *
 * <p>Quality principle (Ch. 2 — Reliability): all I/O is wrapped in
 * try/catch so that a logging failure NEVER crashes the caller.
 */
public final class AuditLogger {

    private static final DateTimeFormatter TS =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private AuditLogger() { /* utility */ }

    /** Record a successful event, e.g. log("alice", "LOGIN", "OK"). */
    public static void log(String actor, String action, String result) {
        write("INFO", actor, action, result, null);
    }

    /** Record a security-significant warning. */
    public static void warn(String actor, String action, String result) {
        write("WARN", actor, action, result, null);
    }

    /** Record an internal error and the throwable that caused it. */
    public static void error(String message, Throwable t) {
        write("ERROR", "system", "INTERNAL_ERROR", message,
              t == null ? null : t.getClass().getSimpleName() + ": " + t.getMessage());
    }

    // ---------- internals -------------------------------------------------

    private static void write(String level, String actor, String action,
                              String result, String detail) {
        // Build a single line with our pipe separator. Newlines in input
        // are stripped to keep one record per line (defense in depth: even
        // if InputValidator is bypassed, log integrity survives).
        String line = String.join(Constants.FIELD_SEPARATOR,
                LocalDateTime.now().format(TS),
                level,
                clean(actor),
                clean(action),
                clean(result),
                detail == null ? "" : clean(detail))
                + System.lineSeparator();

        try {
            Path dir = Paths.get(Constants.DATA_DIR);
            if (!Files.exists(dir)) {
                Files.createDirectories(dir);
            }
            Path log = Paths.get(Constants.AUDIT_LOG);
            Files.write(log, line.getBytes(StandardCharsets.UTF_8),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException ioe) {
            // Last-resort: print to stderr so the error is at least visible.
            // Quality principle (Ch. 2 — Fail Securely): the application
            // continues; we do not crash on a logging failure.
            System.err.println("[AuditLogger] failed to write log: " + ioe.getMessage());
        }
    }

    private static String clean(String s) {
        if (s == null) {
			return "";
		}
        return s.replace(Constants.FIELD_SEPARATOR, "/")
                .replace('\n', ' ')
                .replace('\r', ' ');
    }
}
