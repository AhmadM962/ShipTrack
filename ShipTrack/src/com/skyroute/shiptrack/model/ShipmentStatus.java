package com.skyroute.shiptrack.model;

/**
 * Shipment status values.
 *
 * <p>The brief specifies these exact states:
 * <ul>
 *   <li>Dispatcher updates: "pending", "in transit", "delivered"</li>
 *   <li>Driver updates:     "picked up", "in transit", "delivered"</li>
 * </ul>
 * We model them as a strict enum and enforce a sane state machine in
 * {@link Shipment#advanceTo(ShipmentStatus)}.
 */
public enum ShipmentStatus {
    PENDING,
    PICKED_UP,
    IN_TRANSIT,
    DELIVERED;

    /** Tolerant parser ("in transit", "IN_TRANSIT", "in-transit" all map to IN_TRANSIT). */
    public static ShipmentStatus fromString(String s) {
        if (s == null) {
			throw new IllegalArgumentException("Status is required");
		}
        String norm = s.trim().toUpperCase(java.util.Locale.ROOT).replace(' ', '_').replace('-', '_');
        for (ShipmentStatus st : values()) {
            if (st.name().equals(norm)) {
				return st;
			}
        }
        throw new IllegalArgumentException("Unknown status: " + s);
    }

    /** Lower-case label with spaces, e.g. "in transit". */
    public String label() {
    	return name().toLowerCase(java.util.Locale.ROOT).replace('_', ' ');
    }

    /**
     * Allowed forward transitions (one of the more important safety
     * checks).  We allow:
     *  PENDING    → PICKED_UP | IN_TRANSIT
     *  PICKED_UP  → IN_TRANSIT | DELIVERED
     *  IN_TRANSIT → DELIVERED
     *  DELIVERED  → (terminal)
     *
     * <p>Quality + Security: defining transitions in one place stops a
     * driver from regressing a delivered package back to "pending".
     */
    public boolean canMoveTo(ShipmentStatus next) {
        if (next == null || next == this) {
			return false;
		}
        switch (this) {
            case PENDING:    return next == PICKED_UP || next == IN_TRANSIT;
            case PICKED_UP:  return next == IN_TRANSIT || next == DELIVERED;
            case IN_TRANSIT: return next == DELIVERED;
            case DELIVERED:  return false;
            default:         return false;
        }
    }
}
