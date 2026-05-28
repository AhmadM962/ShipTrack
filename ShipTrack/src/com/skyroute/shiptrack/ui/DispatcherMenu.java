package com.skyroute.shiptrack.ui;

import java.util.List;

import com.skyroute.shiptrack.model.Role;
import com.skyroute.shiptrack.model.Shipment;
import com.skyroute.shiptrack.model.ShipmentStatus;
import com.skyroute.shiptrack.model.User;
import com.skyroute.shiptrack.repository.ShipmentRepository;
import com.skyroute.shiptrack.repository.UserRepository;
import com.skyroute.shiptrack.util.AuditLogger;
import com.skyroute.shiptrack.util.ConsoleUI;
import com.skyroute.shiptrack.util.InputValidator;

/**
 * Dispatcher menu — implements the brief's dispatcher requirements:
 * assign deliveries to drivers, view/update personnel info, update
 * delivery status (pending / in transit / delivered).
 */
public class DispatcherMenu {

    private final ConsoleUI io;
    private final User me;
    private final UserRepository users;
    private final ShipmentRepository shipments;

    public DispatcherMenu(ConsoleUI io, User me,
                          UserRepository users, ShipmentRepository shipments) {
        this.io        = io;
        this.me        = me;
        this.users     = users;
        this.shipments = shipments;
    }

    public void run() {
        while (true) {
            io.println("");
            io.println("=== Dispatcher Menu (" + me.getUsername() + ") ===");
            io.println("1) Assign delivery to driver");
            io.println("2) Update delivery status");
            io.println("3) View all shipments");
            io.println("4) View / update my profile");
            io.println("0) Logout");

            int choice = io.promptInt("> ");
            switch (choice) {
                case 1: assignDelivery(); break;
                case 2: updateStatus();   break;
                case 3: listShipments();  break;
                case 4: editProfile();    break;
                case 0: return;
                default: io.error("Unknown option.");
            }
        }
    }

    private void assignDelivery() {
        String shipId = io.prompt("Shipment ID: ");
        Shipment s = shipments.findById(shipId);
        if (s == null) { io.error("No such shipment."); return; }
        String driver = io.prompt("Driver username: ");
        User d = users.findByUsername(driver);
        if (d == null || d.getRole() != Role.DELIVERY_PERSONNEL) {
            io.error("That user is not a delivery person.");
            return;
        }
        s.assignDriver(driver);
        shipments.save(s);
        AuditLogger.log(me.getUsername(), "ASSIGN_DELIVERY", shipId + " -> " + driver);
        io.println("Assigned " + shipId + " to " + driver + ".");
    }

    private void updateStatus() {
        String shipId = io.prompt("Shipment ID: ");
        Shipment s = shipments.findById(shipId);
        if (s == null) { io.error("No such shipment."); return; }
        // Brief: dispatchers update to pending, in transit, delivered.
        io.println("Allowed: pending | in transit | delivered");
        String label = io.prompt("New status: ");
        ShipmentStatus next;
        try {
            next = ShipmentStatus.fromString(label);
        } catch (RuntimeException re) {
            io.error("Invalid status."); return;
        }
        if (next == ShipmentStatus.PICKED_UP) {
            io.error("Dispatchers cannot set 'picked up' (driver-only state).");
            return;
        }
        if (!s.advanceTo(next)) {
            io.error("Illegal transition from " + s.getStatus().label() + " to " + next.label() + ".");
            return;
        }
        shipments.save(s);
        AuditLogger.log(me.getUsername(), "UPDATE_STATUS", shipId + " -> " + next.label());
        io.println("Status updated.");
    }

    private void listShipments() {
        List<Shipment> all = shipments.findAll();
        if (all.isEmpty()) { io.info("No shipments yet."); return; }
        io.println("");
        for (Shipment s : all) {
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
