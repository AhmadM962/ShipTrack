package com.skyroute.shiptrack.repository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.skyroute.shiptrack.auth.PasswordHasher;
import com.skyroute.shiptrack.model.Role;
import com.skyroute.shiptrack.model.User;
import com.skyroute.shiptrack.util.AuditLogger;
import com.skyroute.shiptrack.util.Constants;

/**
 * Loads, saves and queries users from {@code data/users.dat}.
 *
 * <p><b>Quality principle (Ch. 2 — Reliability):</b> writes are atomic
 * via temp-file-then-rename, so a crash mid-write cannot corrupt the
 * users file.
 *
 * <p><b>Quality principle (Ch. 2 — Maintainability):</b> the in-memory
 * map is rebuilt from the file on demand, keeping persistence and memory
 * always in sync without a complex caching layer.
 */
public class UserRepository {

    private final Path file;
    private final Map<String, User> byUsername = new HashMap<>();

    public UserRepository() {
        this.file = Paths.get(Constants.USERS_FILE);
        ensureDataDir();
        load();
    }

    private void ensureDataDir() {
        Path dir = Paths.get(Constants.DATA_DIR);
        try {
            if (!Files.exists(dir)) {
				Files.createDirectories(dir);
			}
        } catch (IOException e) {
            AuditLogger.error("Cannot create data dir", e);
        }
    }

    /** Load all users from the file into memory. */
    public synchronized void load() {
        byUsername.clear();
        if (!Files.exists(file)) {
            bootstrapAdminIfMissing();
            return;
        }
        try {
            List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
            for (String line : lines) {
                if (line.isEmpty()) {
					continue;
				}
                try {
                    User u = User.fromRecord(line);
                    byUsername.put(u.getUsername(), u);
                } catch (RuntimeException re) {
                    AuditLogger.warn("system", "LOAD_USER", "BAD_RECORD: " + re.getMessage());
                }
            }
        } catch (IOException ioe) {
            AuditLogger.error("Failed to read users file", ioe);
        }
        bootstrapAdminIfMissing();
    }

    /**
     * On first run there is no admin yet; create one with the default
     * credentials so the system can be used at all.  The admin is then
     * forced to change the password (logic in {@code AdminMenu}).
     */
    private void bootstrapAdminIfMissing() {
        boolean hasAdmin = byUsername.values().stream().anyMatch(u -> u.getRole() == Role.ADMIN);
        if (hasAdmin) {
			return;
		}
        try {
            String[] sh = PasswordHasher.hashWithNewSalt(
                    Constants.DEFAULT_ADMIN_PASSWORD.toCharArray());
            User admin = new User(
                    Constants.DEFAULT_ADMIN_USERNAME,
                    Role.ADMIN,
                    sh[0], sh[1],
                    false, 0,
                    "System Administrator",
                    "0000000000",
                    "0000000000"
            );
            byUsername.put(admin.getUsername(), admin);
            persistAll();
            AuditLogger.warn("system", "BOOTSTRAP_ADMIN",
                    "default admin created — change password on first login");
        } catch (GeneralSecurityException gse) {
            AuditLogger.error("Failed to bootstrap admin", gse);
        }
    }

    public synchronized User findByUsername(String username) {
        return byUsername.get(username);
    }

    public synchronized boolean exists(String username) {
        return byUsername.containsKey(username);
    }

    /** All users, sorted by username for stable display in menus. */
    public synchronized List<User> findAll() {
        List<User> list = new ArrayList<>(byUsername.values());
        list.sort((a, b) -> a.getUsername().compareTo(b.getUsername()));
        return Collections.unmodifiableList(list);
    }

    public synchronized List<User> findByRole(Role role) {
        List<User> out = new ArrayList<>();
        for (User u : byUsername.values()) {
            if (u.getRole() == role) {
				out.add(u);
			}
        }
        out.sort((a, b) -> a.getUsername().compareTo(b.getUsername()));
        return out;
    }

    /** Insert or update a user, then persist. */
    public synchronized void save(User user) {
        byUsername.put(user.getUsername(), user);
        persistAll();
    }

    /** Remove a user (admin operation), then persist. */
    public synchronized boolean remove(String username) {
        User removed = byUsername.remove(username);
        if (removed == null) {
			return false;
		}
        persistAll();
        return true;
    }

    /**
     * Atomic write: write the whole table to a sibling temp file, then
     * rename over the real file in one step.  A power failure mid-write
     * leaves either the old file (renamed never happened) or the new
     * file (rename completed) — never a half-written file.
     */
    private void persistAll() {
        Path tmp = null;
        try {
            tmp = Files.createTempFile(Paths.get(Constants.DATA_DIR), "users", ".tmp");
            List<String> lines = new ArrayList<>();
            for (User u : byUsername.values()) {
                lines.add(u.toRecord());
            }
            Files.write(tmp, lines, StandardCharsets.UTF_8);
            Files.move(tmp, file,
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException ioe) {
            AuditLogger.error("Failed to persist users", ioe);
            if (tmp != null) {
            	try {
            	    Files.deleteIfExists(tmp);
            	} catch (IOException ignore) {
            	    System.err.println("[Cleanup] Could not delete temp file: " + ignore.getMessage());
            	}
            }
        }
    }
}
