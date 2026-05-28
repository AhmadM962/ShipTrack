package com.skyroute.shiptrack.ui;

import java.util.List;

import com.skyroute.shiptrack.model.Shipment;
import com.skyroute.shiptrack.model.User;
import com.skyroute.shiptrack.repository.ShipmentRepository;
import com.skyroute.shiptrack.repository.UserRepository;
import com.skyroute.shiptrack.util.AuditLogger;
import com.skyroute.shiptrack.util.ConsoleUI;
import com.skyroute.shiptrack.util.InputValidator;

/**
 * Customer menu — implements the brief's customer requirements:
 * register (handled in {@code App}), login (handled in {@code AuthService}),
 * create shipment, track package, view/update personal info.
 */
public class CustomerMenu {

    private final ConsoleUI io;
    private final User me;
    private final UserRepository users;
    private final ShipmentRepository shipments;

    public CustomerMenu(ConsoleUI io, User me,
                        UserRepository users, ShipmentRepository shipments) {
        this.io        = io;
        this.me        = me;
        this.users     = users;
        this.shipments = shipments;
    }

    public void run() {
        while (true) {
            io.println("");
            io.println("=== Customer Menu (" + me.getUsername() + ") ===");
            io.println("1) Create shipment request");
            io.println("2) Track my shipments");
            io.println("3) View / update my profile");
            io.println("0) Logout");

            int choice = io.promptInt("> ");
            switch (choice) {
                case 1: createShipment(); break;
                case 2: trackMine();      break;
                case 3: editProfile();    break;
                case 0: return;
                default: io.error("Unknown option.");
            }
        }
    }

    private void createShipment() {
        String desc = io.prompt("Package description (free text, no '|'): ");
        if (!InputValidator.isStorageSafe(desc) || desc.isEmpty() || desc.length() > 200) {
            io.error("Description is required and must be storage-safe (no '|', newlines, control chars), up to 200 chars.");
            return;
        }
        String id = shipments.nextId();
        Shipment s = Shipment.newRequest(id, me.getUsername(), desc);
        shipments.save(s);
        AuditLogger.log(me.getUsername(), "CREATE_SHIPMENT", id);
        io.println("Created shipment " + id + " (status: " + s.getStatus().label() + ").");
    }

    private void trackMine() {
        List<Shipment> mine = shipments.findByCustomer(me.getUsername());
        if (mine.isEmpty()) { io.info("No shipments yet."); return; }
        io.println("");
        for (Shipment s : mine) {
			io.println("  " + s);
		}
    }

    private void editProfile() {
        io.println("Current: " + me.getFullName() + " | id=" + me.getIdNumber()
                + " | phone=" + me.getContactNumber());
        String name = io.prompt("New full name (blank=keep): ");
        if (!name.isEmpty()) {
            if (!InputValidator.isValidName(name)) { io.error("Invalid name."); return; }
            me.setFullName(name);
        }
        String phone = io.prompt("New phone (blank=keep): ");
        if (!phone.isEmpty()) {
            if (!InputValidator.isValidPhone(phone)) { io.error("Invalid phone."); return; }
            me.setContactNumber(phone);
        }
        users.save(me);
        AuditLogger.log(me.getUsername(), "UPDATE_PROFILE", "self");
        io.println("Profile saved.");
    }
}
