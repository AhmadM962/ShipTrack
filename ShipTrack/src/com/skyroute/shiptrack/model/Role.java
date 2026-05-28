package com.skyroute.shiptrack.model;

/**
 * The four user roles defined by the assignment brief.
 *
 * <p>Security principle (Ch. 2 — Least Privilege): each role only sees the
 * functionality that role needs.  The router in {@code App} dispatches to
 * the matching menu, so a Customer literally cannot reach AdminMenu code.
 */
public enum Role {
    ADMIN,
    DISPATCHER,
    CUSTOMER,
    DELIVERY_PERSONNEL;

    /**
     * Tolerant parser for human-typed input ("admin", "Customer", etc.)
     * Quality principle (Ch. 2 — Usability): users should not have to
     * type SHOUTING_CASE.
     */
    public static Role fromString(String s) {
        if (s == null) {
            throw new IllegalArgumentException("Role is required");
        }
        String norm = s.trim().toUpperCase(java.util.Locale.ROOT).replace(' ', '_').replace('-', '_');
        for (Role r : values()) {
            if (r.name().equals(norm)) {
				return r;
			}
        }
        // Friendly synonyms
        if ("DRIVER".equals(norm) || "DELIVERY".equals(norm)) {
            return DELIVERY_PERSONNEL;
        }
        throw new IllegalArgumentException("Unknown role: " + s);
    }

    /** Pretty label for menus and messages. */
    public String label() {
        switch (this) {
            case ADMIN:              return "System Admin";
            case DISPATCHER:         return "Dispatcher";
            case CUSTOMER:           return "Customer";
            case DELIVERY_PERSONNEL: return "Delivery Personnel";
            default:                 return name();
        }
    }
}
