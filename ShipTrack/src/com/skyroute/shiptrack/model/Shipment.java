package com.skyroute.shiptrack.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import com.skyroute.shiptrack.util.Constants;

/**
 * A package shipment.
 *
 * <p>Persistence layout (one line per shipment):
 *
 * <pre>
 * id | customerUsername | driverUsername | description | status | createdAt
 * </pre>
 *
 * <p>Quality principle (Ch. 2 — Reliability): the {@link #advanceTo}
 * method enforces the legal state machine, so callers cannot accidentally
 * set an invalid status.
 */
public class Shipment {

    private static final DateTimeFormatter TS = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final String id;
    private final String customerUsername;
    private String driverUsername;        // empty until dispatcher assigns
    private final String description;
    private ShipmentStatus status;
    private final LocalDateTime createdAt;

    public Shipment(String id, String customerUsername, String driverUsername,
                    String description, ShipmentStatus status, LocalDateTime createdAt) {
        this.id               = id;
        this.customerUsername = customerUsername;
        this.driverUsername   = driverUsername == null ? "" : driverUsername;
        this.description      = description;
        this.status           = status;
        this.createdAt        = createdAt;
    }

    /** Convenience constructor for newly-created shipments. */
    public static Shipment newRequest(String id, String customerUsername, String description) {
        return new Shipment(id, customerUsername, "", description,
                ShipmentStatus.PENDING, LocalDateTime.now());
    }

    public String          getId()               { return id; }
    public String          getCustomerUsername() { return customerUsername; }
    public String          getDriverUsername()   { return driverUsername; }
    public String          getDescription()      { return description; }
    public ShipmentStatus  getStatus()           { return status; }
    public LocalDateTime   getCreatedAt()        { return createdAt; }

    public void assignDriver(String driverUsername) {
        if (driverUsername == null || driverUsername.isEmpty()) {
            throw new IllegalArgumentException("Driver username required");
        }
        this.driverUsername = driverUsername;
    }

    /**
     * Advance to the next status, only if the transition is allowed.
     * @return true on success, false if the move is illegal.
     */
    public boolean advanceTo(ShipmentStatus next) {
        if (!status.canMoveTo(next)) {
			return false;
		}
        this.status = next;
        return true;
    }

    public String toRecord() {
        return String.join(Constants.FIELD_SEPARATOR,
                id,
                customerUsername,
                driverUsername,
                description.replace('|', '/'),  // safety net: pipes get sanitised
                status.name(),
                createdAt.format(TS));
    }

    public static Shipment fromRecord(String line) {
        String[] parts = line.split(Constants.FIELD_SEPARATOR_REGEX, -1);
        if (parts.length != 6) {
            throw new IllegalArgumentException("Bad shipment record");
        }
        return new Shipment(
                parts[0],
                parts[1],
                parts[2],
                parts[3],
                ShipmentStatus.valueOf(parts[4]),
                LocalDateTime.parse(parts[5], TS)
        );
    }

    @Override
    public String toString() {
        return String.format("%s [%s] customer=%s driver=%s desc=%s",
                id, status.label(), customerUsername,
                driverUsername.isEmpty() ? "(none)" : driverUsername,
                description);
    }
}
