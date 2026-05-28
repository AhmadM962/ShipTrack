package com.skyroute.shiptrack;

import java.util.Scanner;

import com.skyroute.shiptrack.auth.AuthService;
import com.skyroute.shiptrack.auth.PasswordHasher;
import com.skyroute.shiptrack.auth.PasswordPolicy;
import com.skyroute.shiptrack.model.Role;
import com.skyroute.shiptrack.model.User;
import com.skyroute.shiptrack.repository.ShipmentRepository;
import com.skyroute.shiptrack.repository.UserRepository;
import com.skyroute.shiptrack.ui.AdminMenu;
import com.skyroute.shiptrack.ui.CustomerMenu;
import com.skyroute.shiptrack.ui.DispatcherMenu;
import com.skyroute.shiptrack.ui.DriverMenu;
import com.skyroute.shiptrack.util.AuditLogger;
import com.skyroute.shiptrack.util.ConsoleUI;
import com.skyroute.shiptrack.util.InputValidator;

/**
 * Application entry point.
 *
 * <p>This class is intentionally small.  Its only job is to:
 * <ol>
 *   <li>Wire the singletons (repositories, services, policy) together.</li>
 *   <li>Show a top-level "login or register" menu.</li>
 *   <li>After a successful login, hand control to the matching role
 *       menu (Least Privilege — a Customer never reaches AdminMenu).</li>
 * </ol>
 *
 * <p>Run from Eclipse: right-click {@code App.java} → Run As → Java
 * Application.  See {@code README.md} for full instructions.
 */
public class App {

    public static void main(String[] args) {
        // Quality principle (Ch. 2 — Reliability): a single try/catch at
        // the top so an unexpected failure prints a friendly message and
        // is logged, instead of dumping a stack trace at the user.
        try {
            new App().runMainLoop();
        } catch (Throwable t) {
            AuditLogger.error("Fatal error in main", t);
            System.err.println("A fatal error occurred. See data/audit.log for details.");
        }
    }

    private void runMainLoop() {
        // Wire dependencies (constructor injection — Quality: Testability).
        UserRepository users         = new UserRepository();
        ShipmentRepository shipments = new ShipmentRepository();
        PasswordPolicy policy        = PasswordPolicy.loadOrDefault();
        AuthService auth             = new AuthService(users, policy);
        ConsoleUI io                 = new ConsoleUI(new Scanner(System.in));

        io.println("==========================================");
        io.println("  ShipTrack — SkyRoute Solutions");
        io.println("  Secure Coding 00203420 demo build");
        io.println("==========================================");
        io.println("Default admin (first run only): "
                + com.skyroute.shiptrack.util.Constants.DEFAULT_ADMIN_USERNAME
                + " / " + com.skyroute.shiptrack.util.Constants.DEFAULT_ADMIN_PASSWORD);
        io.println("(Admin must change the password on first login.)");

        while (true) {
            io.println("");
            io.println("--- Welcome ---");
            io.println("1) Login");
            io.println("2) Register as a new Customer");
            io.println("0) Exit");

            int choice = io.promptInt("> ");
            switch (choice) {
                case 1: doLogin(io, users, shipments, policy, auth); break;
                case 2: doRegisterCustomer(io, users, policy);       break;
                case 0:
                    io.println("Goodbye.");
                    return;
                default:
                    io.error("Unknown option.");
            }
        }
    }

    private void doLogin(ConsoleUI io, UserRepository users,
                         ShipmentRepository shipments, PasswordPolicy policy,
                         AuthService auth) {
        String username = io.prompt("Username: ");
        char[] password = io.promptPassword("Password: ");

        AuthService.AuthResult result = auth.login(username, password);
        // Best-effort: wipe the password buffer after use.
        if (password != null) {
			java.util.Arrays.fill(password, '\0');
		}

        io.println(result.message);
        if (result.outcome != AuthService.AuthOutcome.OK) {
			return;
		}

        // Role-based dispatch — the heart of Least Privilege.
        User u = result.user;
        switch (u.getRole()) {
            case ADMIN:
                new AdminMenu(io, u, users, policy, auth).run();
                break;
            case DISPATCHER:
                new DispatcherMenu(io, u, users, shipments).run();
                break;
            case CUSTOMER:
                new CustomerMenu(io, u, users, shipments).run();
                break;
            case DELIVERY_PERSONNEL:
                new DriverMenu(io, u, shipments).run();
                break;
            default:
                io.error("Role not recognised.");
        }
    }

    private void doRegisterCustomer(ConsoleUI io, UserRepository users, PasswordPolicy policy) {
        // Brief: customers register themselves with name, ID and contact number.
        io.println("\n-- New Customer registration --");
        String username = io.prompt("Choose a username (3-20 letters/digits/._-): ");
        if (!InputValidator.isValidUsername(username)) { io.error("Invalid username."); return; }
        if (users.exists(username)) { io.error("Username already taken."); return; }

        String fullName = io.prompt("Full name: ");
        if (!InputValidator.isValidName(fullName)) { io.error("Invalid name."); return; }
        String idNumber = io.prompt("ID number: ");
        if (!InputValidator.isValidId(idNumber)) { io.error("Invalid ID."); return; }
        String contact = io.prompt("Contact number: ");
        if (!InputValidator.isValidPhone(contact)) { io.error("Invalid phone."); return; }

        char[] pwd = io.promptPassword("Choose a password: ");
        String violations = policy.describeViolations(pwd);
        if (violations != null) { io.println(violations); return; }

        try {
            String[] sh = PasswordHasher.hashWithNewSalt(pwd);
            User u = new User(username, Role.CUSTOMER, sh[0], sh[1], false, 0,
                    fullName, idNumber, contact);
            users.save(u);
            AuditLogger.log(username, "REGISTER_CUSTOMER", "OK");
            io.println("Welcome, " + fullName + "! You can now log in.");
        } catch (Exception e) {
            io.error("Registration failed: " + e.getMessage());
            AuditLogger.error("Customer registration failed", e);
        } finally {
            if (pwd != null) {
				java.util.Arrays.fill(pwd, '\0');
			}
        }
    }
}
