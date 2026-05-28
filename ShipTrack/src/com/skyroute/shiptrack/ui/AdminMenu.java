package com.skyroute.shiptrack.ui;

import com.skyroute.shiptrack.auth.AuthService;
import com.skyroute.shiptrack.auth.PasswordHasher;
import com.skyroute.shiptrack.auth.PasswordPolicy;
import com.skyroute.shiptrack.model.Role;
import com.skyroute.shiptrack.model.User;
import com.skyroute.shiptrack.repository.UserRepository;
import com.skyroute.shiptrack.util.AuditLogger;
import com.skyroute.shiptrack.util.ConsoleUI;
import com.skyroute.shiptrack.util.Constants;
import com.skyroute.shiptrack.util.InputValidator;

/**
 * The Admin menu — implements every admin requirement from the brief:
 * register dispatchers, register drivers, remove users, define password
 * policy, define max attempts, lock/unlock accounts.
 *
 * <p>Security principle (Ch. 2 — Least Privilege): no other menu can
 * call into these methods.  A Customer or Dispatcher who somehow lands
 * here cannot — the construction of this object is gated by the role
 * check in {@code App}.
 */
public class AdminMenu {

    private final ConsoleUI io;
    private final User currentAdmin;
    private final UserRepository users;
    private final PasswordPolicy policy;
    private final AuthService auth;

    public AdminMenu(ConsoleUI io, User admin, UserRepository users,
                     PasswordPolicy policy, AuthService auth) {
        this.io           = io;
        this.currentAdmin = admin;
        this.users        = users;
        this.policy       = policy;
        this.auth         = auth;
    }

    public void run() {
        // Defense in Depth: if the admin still has the default password,
        // force a change on first login.
        if (PasswordHasher.verify(Constants.DEFAULT_ADMIN_PASSWORD.toCharArray(),
                currentAdmin.getSalt(), currentAdmin.getHash())) {
            io.println("\nThis is the first login on the default admin account.");
            io.println("You must change the password before continuing.");
            forcePasswordChange();
        }

        while (true) {
            io.println("");
            io.println("=== Admin Menu (" + currentAdmin.getUsername() + ") ===");
            io.println("1) Register new dispatcher");
            io.println("2) Register new delivery personnel");
            io.println("3) Remove dispatcher / delivery personnel");
            io.println("4) Define password policy");
            io.println("5) Define max login attempts");
            io.println("6) Lock account");
            io.println("7) Unlock account");
            io.println("8) List all users");
            io.println("9) Change my password");
            io.println("0) Logout");

            int choice = io.promptInt("> ");
            switch (choice) {
                case 1: registerStaff(Role.DISPATCHER); break;
                case 2: registerStaff(Role.DELIVERY_PERSONNEL); break;
                case 3: removeStaff(); break;
                case 4: configurePasswordPolicy(); break;
                case 5: configureMaxAttempts(); break;
                case 6: lockAccount(true); break;
                case 7: lockAccount(false); break;
                case 8: listUsers(); break;
                case 9: forcePasswordChange(); break;
                case 0: io.println("Logging out..."); return;
                default: io.error("Unknown option.");
            }
        }
    }

    // ---------- Operations ------------------------------------------------

    private void registerStaff(Role role) {
        io.println("\n-- Register new " + role.label() + " --");
        String username = io.prompt("Username (3-20 chars, letters/digits/._-): ");
        if (!InputValidator.isValidUsername(username)) { io.error("Invalid username."); return; }
        if (users.exists(username)) { io.error("Username already taken."); return; }

        String fullName = io.prompt("Full name: ");
        if (!InputValidator.isValidName(fullName)) { io.error("Invalid name."); return; }
        String idNumber = io.prompt("ID number: ");
        if (!InputValidator.isValidId(idNumber)) { io.error("Invalid ID."); return; }
        String contact = io.prompt("Contact number: ");
        if (!InputValidator.isValidPhone(contact)) { io.error("Invalid phone."); return; }

        char[] pwd = io.promptPassword("Initial password: ");
        String violations = policy.describeViolations(pwd);
        if (violations != null) { io.println(violations); return; }

        try {
            String[] sh = PasswordHasher.hashWithNewSalt(pwd);
            User u = new User(username, role, sh[0], sh[1], false, 0, fullName, idNumber, contact);
            users.save(u);
            AuditLogger.log(currentAdmin.getUsername(), "REGISTER_" + role.name(), username);
            io.println("Registered " + role.label() + " '" + username + "'.");
        } catch (Exception e) {
            io.error("Failed to register: " + e.getMessage());
            AuditLogger.error("Register failed", e);
        }
    }

    private void removeStaff() {
        String username = io.prompt("Username to remove: ");
        if (!InputValidator.isValidUsername(username)) { io.error("Invalid username."); return; }
        User u = users.findByUsername(username);
        if (u == null) { io.error("No such user."); return; }
        if (u.getRole() == Role.ADMIN || u.getRole() == Role.CUSTOMER) {
            io.error("Brief allows removing only Dispatchers and Delivery Personnel.");
            return;
        }
        users.remove(username);
        AuditLogger.log(currentAdmin.getUsername(), "REMOVE_USER", username);
        io.println("Removed " + username + ".");
    }

    private void configurePasswordPolicy() {
        io.println("\n-- Password policy (current: " + policy + ") --");
        policy.setMinLength(io.promptInt("Min length: "));
        policy.setMinUppercase(io.promptInt("Min uppercase: "));
        policy.setMinLowercase(io.promptInt("Min lowercase: "));
        policy.setMinDigits(io.promptInt("Min digits: "));
        policy.setMinSpecial(io.promptInt("Min special: "));
        policy.save();
        AuditLogger.log(currentAdmin.getUsername(), "POLICY_UPDATE", policy.toString());
        io.println("Updated: " + policy);
    }

    private void configureMaxAttempts() {
        int n = io.promptInt("Max login attempts: ");
        policy.setMaxLoginAttempts(n);
        policy.save();
        AuditLogger.log(currentAdmin.getUsername(), "MAX_ATTEMPTS_UPDATE",
                String.valueOf(policy.getMaxLoginAttempts()));
        io.println("Max login attempts is now " + policy.getMaxLoginAttempts() + ".");
    }

    private void lockAccount(boolean lock) {
        String username = io.prompt("Username: ");
        User u = users.findByUsername(username);
        if (u == null) { io.error("No such user."); return; }
        u.setLocked(lock);
        if (!lock) {
			u.resetFailedAttempts();
		}
        users.save(u);
        AuditLogger.log(currentAdmin.getUsername(),
                lock ? "LOCK_ACCOUNT" : "UNLOCK_ACCOUNT", username);
        io.println((lock ? "Locked " : "Unlocked ") + username + ".");
    }

    private void listUsers() {
        io.println("\n-- All users --");
        for (User u : users.findAll()) {
			io.println("  " + u);
		}
    }

    private void forcePasswordChange() {
        char[] pwd = io.promptPassword("New password: ");
        String violations = policy.describeViolations(pwd);
        if (violations != null) { io.println(violations); return; }
        if (!auth.changePassword(currentAdmin, pwd)) {
            io.error("Failed to change password.");
            return;
        }
        io.println("Password updated.");
    }
}
