package com.skyroute.shiptrack.ui;

import java.util.List;

import com.skyroute.shiptrack.model.Shipment;
import com.skyroute.shiptrack.model.ShipmentStatus;
import com.skyroute.shiptrack.model.User;
import com.skyroute.shiptrack.repository.ShipmentRepository;
import com.skyroute.shiptrack.util.AuditLogger;
import com.skyroute.shiptrack.util.ConsoleUI;

/**
 * Delivery personnel menu — implements the brief's driver requirements:
 * view assigned deliveries, update delivery status (picked up / in
 * transit / delivered).
 */
public class DriverMenu {

    private final ConsoleUI io;
    private final User me;
    private final ShipmentRepository shipments;

    public DriverMenu(ConsoleUI io, User me, ShipmentRepository shipments) {
        this.io        = io;
        this.me        = me;
        this.shipments = shipments;
    }

    public void run() {
        while (true) {
            io.println("");
            io.println("=== Delivery Personnel Menu (" + me.getUsername() + ") ===");
            io.println("1) View my assigned deliveries");
            io.println("2) Update status of a delivery");
            io.println("0) Logout");

            int choice = io.promptInt("> ");
            switch (choice) {
                case 1: viewMine();    break;
                case 2: updateStatus();break;
                case 0: return;
                default: io.error("Unknown option.");
            }
        }
    }

    private void viewMine() {
        List<Shipment> mine = shipments.findByDriver(me.getUsername());
        if (mine.isEmpty()) { io.info("No assigned deliveries."); return; }
        io.println("");
        for (Shipment s : mine) {
			io.println("  " + s);
		}
    }

    private void updateStatus() {
        String shipId = io.prompt("Shipment ID: ");
        Shipment s = shipments.findById(shipId);
        if (s == null) { io.error("No such shipment."); return; }
        // Least Privilege: a driver can only update shipments assigned to them.
        if (!me.getUsername().equals(s.getDriverUsername())) {
            io.error("That shipment is not assigned to you.");
            AuditLogger.warn(me.getUsername(), "UPDATE_STATUS", "DENIED " + shipId);
            return;
        }
        // Brief: driver updates to picked up, in transit, delivered.
        io.println("Allowed: picked up | in transit | delivered");
        String label = io.prompt("New status: ");
        ShipmentStatus next;
        try {
            next = ShipmentStatus.fromString(label);
        } catch (RuntimeException re) {
            io.error("Invalid status."); return;
        }
        if (next == ShipmentStatus.PENDING) {
            io.error("Drivers cannot revert to 'pending'.");
            return;
        }
        if (!s.advanceTo(next)) {
            io.error("Illegal transition from " + s.getStatus().label()
                    + " to " + next.label() + ".");
            return;
        }
        shipments.save(s);
        AuditLogger.log(me.getUsername(), "UPDATE_STATUS", shipId + " -> " + next.label());
        io.println("Status updated.");
    }
}
