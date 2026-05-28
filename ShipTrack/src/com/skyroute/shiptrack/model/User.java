package com.skyroute.shiptrack.model;

import com.skyroute.shiptrack.util.Constants;

/**
 * Application user.  All four roles share these fields, so a single class
 * with a {@link Role} enum is simpler and easier to maintain than four
 * subclasses (Ch. 2 — Keep It Simple).
 *
 * <p>Persistence layout in {@code users.dat} (one record per line):
 *
 * <pre>
 * username | role | salt(b64) | hash(b64) | locked | failedAttempts |
 * fullName | idNumber | contactNumber
 * </pre>
 *
 * The salt and hash columns are <em>only</em> populated for the password
 * (Ch. 7 — store a salted hash, never the plaintext).
 */
public class User {

    private final String username;   // immutable: prevents accidental rename
    private final Role   role;       // immutable: prevents privilege escalation
    private String  salt;            // Base64
    private String  hash;            // Base64
    private boolean locked;
    private int     failedAttempts;
    private String  fullName;
    private String  idNumber;
    private String  contactNumber;

    public User(String username, Role role,
                String salt, String hash,
                boolean locked, int failedAttempts,
                String fullName, String idNumber, String contactNumber) {
        this.username       = username;
        this.role           = role;
        this.salt           = salt;
        this.hash           = hash;
        this.locked         = locked;
        this.failedAttempts = failedAttempts;
        this.fullName       = fullName;
        this.idNumber       = idNumber;
        this.contactNumber  = contactNumber;
    }

    // ---------- Accessors -----------------------------------------------

    public String  getUsername()       { return username; }
    public Role    getRole()           { return role; }
    public String  getSalt()           { return salt; }
    public String  getHash()           { return hash; }
    public boolean isLocked()          { return locked; }
    public int     getFailedAttempts() { return failedAttempts; }
    public String  getFullName()       { return fullName; }
    public String  getIdNumber()       { return idNumber; }
    public String  getContactNumber()  { return contactNumber; }

    // ---------- Mutators (limited surface) -------------------------------

    public void setSaltAndHash(String salt, String hash) {
        this.salt = salt;
        this.hash = hash;
    }

    public void setLocked(boolean locked)        { this.locked = locked; }
    public void incrementFailedAttempts()        { this.failedAttempts++; }
    public void resetFailedAttempts()            { this.failedAttempts = 0; }

    public void setFullName(String fullName)         { this.fullName      = fullName; }
    public void setIdNumber(String idNumber)         { this.idNumber      = idNumber; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }

    // ---------- Serialization -------------------------------------------

    /** Convert to a single line for persistence.  Reverse of {@link #fromRecord(String)}. */
    public String toRecord() {
        return String.join(Constants.FIELD_SEPARATOR,
                username,
                role.name(),
                nullSafe(salt),
                nullSafe(hash),
                Boolean.toString(locked),
                Integer.toString(failedAttempts),
                nullSafe(fullName),
                nullSafe(idNumber),
                nullSafe(contactNumber));
    }

    /** Parse one line of {@code users.dat} into a {@code User}. */
    public static User fromRecord(String line) {
        String[] parts = line.split(Constants.FIELD_SEPARATOR_REGEX, -1);
        if (parts.length != 9) {
            throw new IllegalArgumentException("Bad user record: " + parts.length + " fields");
        }
        return new User(
                parts[0],
                Role.valueOf(parts[1]),
                parts[2],
                parts[3],
                Boolean.parseBoolean(parts[4]),
                Integer.parseInt(parts[5]),
                parts[6],
                parts[7],
                parts[8]
        );
    }

    private static String nullSafe(String s) { return s == null ? "" : s; }

    @Override
    public String toString() {
        // Never include salt or hash here — Ch. 7: do not disclose credentials.
        return String.format("%s [%s] %s lock=%s attempts=%d",
                username, role.name(), fullName, locked, failedAttempts);
    }
}
