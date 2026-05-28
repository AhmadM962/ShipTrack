# ShipTrack — Complete Code Documentation



> **How to read this:** Start from the top. Each section builds on the previous one.
> When a new concept appears (like `enum`, `interface`, `synchronized`) it is explained
> right there in plain language.

---

## Table of Contents

1. [The Big Picture — What Does This App Do?](#1-the-big-picture)
2. [What Is Java? Key Concepts You Need First](#2-key-java-concepts)
3. [Project Folder Structure Explained](#3-folder-structure)
4. [Layer Map — How the Pieces Connect](#4-layer-map)
5. [The Data Files (What Gets Saved to Disk)](#5-data-files)
6. [File-by-File Deep Dive](#6-file-by-file-deep-dive)
   - [Constants.java](#61-constantsjava)
   - [Role.java](#62-rolejava)
   - [ShipmentStatus.java](#63-shipmentstatusjava)
   - [User.java](#64-userjava)
   - [Shipment.java](#65-shipmentjava)
   - [InputValidator.java](#66-inputvalidatorjava)
   - [AuditLogger.java](#67-auditloggerjava)
   - [ConsoleUI.java](#68-consoleuijava)
   - [PasswordHasher.java](#69-passwordhasherjava)
   - [PasswordPolicy.java](#610-passwordpolicyjava)
   - [AuthService.java](#611-authservicejava)
   - [UserRepository.java](#612-userrepositoryjava)
   - [ShipmentRepository.java](#613-shipmentrepositoryjava)
   - [App.java](#614-appjava)
   - [AdminMenu.java](#615-adminmenujava)
   - [DispatcherMenu.java](#616-dispatchermenujava)
   - [CustomerMenu.java](#617-customermenujava)
   - [DriverMenu.java](#618-drivermenujava)
7. [The Test Files Explained](#7-test-files)
8. [Security Principles Used — Explained Simply](#8-security-principles)
9. [How Data Flows Through The App (Full Walkthrough)](#9-data-flow-walkthrough)
10. [Glossary of Every Technical Term Used](#10-glossary)

---

## 1. The Big Picture

### What is ShipTrack?

ShipTrack is a **Java console application** — meaning it runs in a terminal (text window)
with no buttons or graphics. It simulates a package delivery company called *SkyRoute Solutions*.

Think of it like a simplified version of the DHL or FedEx internal system:
- A **Customer** can request a shipment and track it.
- A **Dispatcher** assigns deliveries to drivers and updates their status.
- A **Driver** picks up packages and marks them as delivered.
- An **Admin** manages all users and security settings.

### What Problem Does It Solve?

The course brief is about **Secure Coding** — building software that is hard to attack.
ShipTrack was built to demonstrate:

1. **Password security** — passwords are never stored as plain text.
2. **Role-based access** — a customer can't see admin features.
3. **Input validation** — bad input is rejected before it causes damage.
4. **Audit logging** — every important action is recorded.
5. **Account lockout** — too many wrong passwords locks the account.

### One-Sentence Summary of Each File

| File | What it does |
|------|-------------|
| `App.java` | The front door — starts the program |
| `Role.java` | Defines the 4 user types |
| `User.java` | Stores all info about one user |
| `Shipment.java` | Stores all info about one package |
| `ShipmentStatus.java` | Defines the 4 package states (pending → delivered) |
| `AuthService.java` | Handles login and account lockout |
| `PasswordHasher.java` | Encrypts passwords before storing them |
| `PasswordPolicy.java` | Defines password strength rules |
| `UserRepository.java` | Reads/writes users from the file on disk |
| `ShipmentRepository.java` | Reads/writes shipments from the file on disk |
| `AdminMenu.java` | The screen admin sees after login |
| `DispatcherMenu.java` | The screen dispatcher sees after login |
| `CustomerMenu.java` | The screen customer sees after login |
| `DriverMenu.java` | The screen driver sees after login |
| `InputValidator.java` | Checks that user input is safe and correct |
| `AuditLogger.java` | Writes a log of every important event |
| `ConsoleUI.java` | Helper for reading/printing to the terminal |
| `Constants.java` | All shared numbers and file paths in one place |

---

## 2. Key Java Concepts

Before reading the code, you need to understand these ideas.

### 2.1 Package

```java
package com.skyroute.shiptrack.model;
```

A package is like a folder for your code. It groups related classes together.
`com.skyroute.shiptrack.model` maps directly to the folder `src/com/skyroute/shiptrack/model/`.

**Why use packages?** So that a class named `User` in the `model` package doesn't
clash with a class named `User` in some other library.

### 2.2 Class

```java
public class User { ... }
```

A class is a **blueprint**. It describes what data something holds and what it can do.
Think of it like a cookie cutter — the class is the cutter, and each object is a cookie.

### 2.3 Object / Instance

When you write `new User(...)` you are creating an **instance** of the class — a real
cookie cut from the cutter. Each instance has its own copy of the data.

### 2.4 Field (variable inside a class)

```java
private String username;
private boolean locked;
```

A field is a variable that belongs to an object. Every `User` object has its own
`username` and `locked` value.

- `private` means only code inside this class can read or change it.
- `final` means once it is set in the constructor it can never be changed.

### 2.5 Constructor

```java
public User(String username, Role role, ...) {
    this.username = username;
    this.role = role;
    ...
}
```

A constructor runs when you write `new User(...)`. It fills in the fields with the
values you pass in. `this.username` means "the field called username that belongs to
*this* object" (as opposed to the parameter also named `username`).

### 2.6 Method

```java
public String getUsername() { return username; }
```

A method is a function inside a class. `getUsername()` is a **getter** — it lets
outside code *read* the username field without being able to change it directly.

### 2.7 enum (Enumeration)

```java
public enum Role { ADMIN, DISPATCHER, CUSTOMER, DELIVERY_PERSONNEL; }
```

An enum is a special type that can only be one of a fixed set of values.
Think of it like a traffic light — it can only be RED, YELLOW, or GREEN.
Trying to set it to PURPLE would be a compile error.

**Why use enums?** Because a plain `String` like `"admin"` could be misspelled.
An enum `Role.ADMIN` is checked by the compiler and can never be misspelled.

### 2.8 static

```java
public static boolean isValidUsername(String s) { ... }
```

A `static` method belongs to the **class itself**, not to any particular object.
You call it as `InputValidator.isValidUsername("alice")` — you do not need to
create an `InputValidator` object first.

### 2.9 final class / private constructor

```java
public final class Constants {
    private Constants() { }
}
```

`final class` means nobody can extend (inherit from) this class.
A `private` constructor means nobody can create an instance of it with `new`.
Together, these say: "This class is just a bag of constants. Don't try to use it like an object."

### 2.10 Interface and try-with-resources

```java
try (var in = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
    props.load(in);
}
```

`var` means "figure out the type for me". The parenthesis after `try` is
**try-with-resources** — Java will automatically close the file after the block finishes,
even if an exception occurs. This prevents file handle leaks.

### 2.11 synchronized

```java
public synchronized void save(User user) { ... }
```

`synchronized` means: "if two threads try to call this method at the same time,
make the second one wait". This prevents data corruption. (In a console app with
one user this rarely matters, but it's good practice.)

### 2.12 Exception Handling

```java
try {
    // risky code
} catch (IOException ioe) {
    // what to do if it fails
} finally {
    // always runs, even after an exception
}
```

- `try` — attempt something that might fail.
- `catch` — handle the failure safely.
- `finally` — always runs (used to clean up, like wiping a password from memory).

### 2.13 Regex (Regular Expression)

```java
Pattern.compile("^[A-Za-z0-9._-]{3,20}$")
```

A regex is a pattern for matching text.
- `^` = start of string
- `[A-Za-z0-9._-]` = any letter, digit, dot, underscore, or dash
- `{3,20}` = between 3 and 20 of those characters
- `$` = end of string

So this pattern matches "alice", "bob_42", but rejects "a|b" or "x".

### 2.14 Base64

Base64 is a way of encoding raw **bytes** (binary data) into a printable text string.
A cryptographic salt or hash is a sequence of bytes. To save it in a text file, we
encode it as Base64. The decoder reverses the process.

---

## 3. Folder Structure

```
ShipTrack/
│
├── src/                          ← All production source code
│   └── com/skyroute/shiptrack/
│       ├── App.java              ← Entry point (main method is here)
│       │
│       ├── model/                ← Data blueprints (what things ARE)
│       │   ├── Role.java
│       │   ├── User.java
│       │   ├── Shipment.java
│       │   └── ShipmentStatus.java
│       │
│       ├── auth/                 ← Authentication (proving who you are)
│       │   ├── AuthService.java
│       │   ├── PasswordHasher.java
│       │   └── PasswordPolicy.java
│       │
│       ├── repository/           ← Data storage (reading/writing files)
│       │   ├── UserRepository.java
│       │   └── ShipmentRepository.java
│       │
│       ├── ui/                   ← User interface (the menus)
│       │   ├── AdminMenu.java
│       │   ├── DispatcherMenu.java
│       │   ├── CustomerMenu.java
│       │   └── DriverMenu.java
│       │
│       └── util/                 ← Utilities (helpers used everywhere)
│           ├── Constants.java
│           ├── AuditLogger.java
│           ├── ConsoleUI.java
│           └── InputValidator.java
│
├── test/                         ← JUnit test files
│   └── com/skyroute/shiptrack/
│       ├── auth/
│       │   ├── PasswordHasherTest.java
│       │   ├── PasswordPolicyTest.java
│       │   └── AuthServiceTest.java
│       ├── model/
│       │   └── ShipmentTest.java
│       └── util/
│           └── InputValidatorTest.java
│
└── data/                         ← Created automatically on first run
    ├── users.dat                 ← All user accounts (one per line)
    ├── shipments.dat             ← All shipments (one per line)
    ├── policy.cfg                ← Password policy settings
    └── audit.log                 ← Security event log
```

---

## 4. Layer Map — How the Pieces Connect

```
┌──────────────────────────────────────────────────────────┐
│                     USER (keyboard)                       │
└───────────────────────────┬──────────────────────────────┘
                            │ types into
┌───────────────────────────▼──────────────────────────────┐
│                  App.java  (main loop)                    │
│  Shows welcome screen, login/register menu               │
└───────┬───────────────────────────────────┬──────────────┘
        │ creates                           │ creates
┌───────▼───────┐                   ┌───────▼──────────────┐
│  AuthService  │                   │  Role-based Menu      │
│  (login)      │                   │  Admin / Dispatcher / │
└───────┬───────┘                   │  Customer / Driver    │
        │ uses                      └───────────┬───────────┘
┌───────▼────────────┐                          │ uses
│  PasswordHasher    │              ┌────────────▼──────────┐
│  (PBKDF2 hashing)  │              │  UserRepository       │
└────────────────────┘              │  ShipmentRepository   │
                                    └────────────┬──────────┘
                                                 │ reads/writes
                                    ┌────────────▼──────────┐
                                    │  data/users.dat       │
                                    │  data/shipments.dat   │
                                    └───────────────────────┘

All layers use:
  - InputValidator  (check input before using it)
  - AuditLogger     (record every important event)
  - ConsoleUI       (print/read from terminal)
  - Constants       (shared numbers and paths)
```

---

## 5. Data Files

The app stores everything in plain text files in a `data/` folder.

### 5.1 users.dat

One user per line. Fields separated by `|` (pipe character):

```
admin|ADMIN|base64salt|base64hash|false|0|System Administrator|0000000000|0000000000
alice|CUSTOMER|YWFhYWFh|aGVsbG8=|false|0|Alice Smith|12345678|0797000001
```

Fields in order:
1. `username` — the login name
2. `role` — ADMIN, DISPATCHER, CUSTOMER, or DELIVERY_PERSONNEL
3. `salt` — random bytes in Base64 (used for password hashing)
4. `hash` — the PBKDF2 hash in Base64 (the encrypted password)
5. `locked` — true if the account is locked
6. `failedAttempts` — how many wrong passwords in a row
7. `fullName` — display name
8. `idNumber` — national ID number
9. `contactNumber` — phone number

### 5.2 shipments.dat

One shipment per line:

```
S0001-12345|alice|bob_driver|Fragile glassware|IN_TRANSIT|2025-05-27T14:30:00
```

Fields in order:
1. `id` — auto-generated ID like `S0001-12345`
2. `customerUsername` — who ordered the shipment
3. `driverUsername` — who is delivering it (empty until assigned)
4. `description` — what is in the package
5. `status` — PENDING, PICKED_UP, IN_TRANSIT, or DELIVERED
6. `createdAt` — ISO timestamp

### 5.3 policy.cfg

A Java Properties file (key=value format):

```
minLength=8
minUppercase=1
minLowercase=1
minDigits=1
minSpecial=1
maxLoginAttempts=3
```

### 5.4 audit.log

One event per line:

```
2025-05-27 14:30:00|INFO|alice|LOGIN|OK|
2025-05-27 14:31:05|WARN|bob|LOGIN|BAD_PASSWORD attempt=1|
2025-05-27 14:32:10|WARN|bob|LOGIN|LOCKED_AFTER_ATTEMPTS|
```

Fields: `timestamp | level | actor | action | result | detail`

---

## 6. File-by-File Deep Dive

---

### 6.1 Constants.java

**Full path:** `src/com/skyroute/shiptrack/util/Constants.java`

**Purpose:** A single place to store every "magic number" and file path.

#### Why This Matters

Imagine you hard-code the string `"data/users.dat"` in 10 different files.
Later you want to rename it to `"storage/users.dat"`. You have to find and
change all 10 places and hope you don't miss one. With Constants, you change
it once here and every file that uses `Constants.USERS_FILE` automatically
gets the new value.

#### Line-by-Line Explanation

```java
public final class Constants {
```
`final` = cannot be subclassed. `public` = visible from anywhere.

```java
    private Constants() {
    }
```
Private constructor = nobody can write `new Constants()`. This enforces that
Constants is used as a namespace, not as an object.

```java
    public static final String DATA_DIR       = "data";
    public static final String USERS_FILE     = "data/users.dat";
    public static final String SHIPMENTS_FILE = "data/shipments.dat";
    public static final String POLICY_FILE    = "data/policy.cfg";
    public static final String AUDIT_LOG      = "data/audit.log";
```
`static final` = belongs to the class, never changes. These are the paths
to the files where data is stored.

```java
    public static final String FIELD_SEPARATOR       = "|";
    public static final String FIELD_SEPARATOR_REGEX = "\\|";
```
The pipe `|` is the character that separates fields inside each line of the
data files. The regex version `\\|` is needed because in regex, `|` means "or",
so it must be escaped with a backslash. And because Java strings themselves use
`\` as an escape, you write two backslashes `\\` to get one literal `\`.

```java
    public static final int    PBKDF2_ITERATIONS = 65_536;
    public static final int    PBKDF2_KEY_LENGTH = 256;
    public static final int    SALT_LENGTH_BYTES = 16;
    public static final String PBKDF2_ALGORITHM  = "PBKDF2WithHmacSHA256";
```
These control how passwords are hashed (more on this in PasswordHasher).
- **65,536 iterations** means the computer does the math 65,536 times to make
  brute-force attacks slow. This is the OWASP (security standards) minimum.
- **256-bit key** = 32 bytes of output.
- **16-byte salt** = 128 bits of randomness — enough to defeat rainbow tables
  (pre-computed lists of common password hashes).

```java
    public static final int DEFAULT_MIN_LENGTH   = 8;
    public static final int DEFAULT_MIN_UPPER    = 1;
    public static final int DEFAULT_MIN_LOWER    = 1;
    public static final int DEFAULT_MIN_DIGIT    = 1;
    public static final int DEFAULT_MIN_SPECIAL  = 1;
    public static final int DEFAULT_MAX_ATTEMPTS = 3;
```
Default password rules. At least 8 characters, 1 uppercase, 1 lowercase,
1 digit, 1 special character. Lock after 3 failed attempts.

```java
    public static final String DEFAULT_ADMIN_USERNAME = "admin";
    public static final String DEFAULT_ADMIN_PASSWORD = "Admin@123";
```
The first-time admin credentials. The admin is forced to change this on
first login (implemented in AdminMenu).

---

### 6.2 Role.java

**Full path:** `src/com/skyroute/shiptrack/model/Role.java`

**Purpose:** Defines the four types of users.

#### Line-by-Line Explanation

```java
public enum Role {
    ADMIN,
    DISPATCHER,
    CUSTOMER,
    DELIVERY_PERSONNEL;
```
An enum with 4 values. Commas between values, semicolon after the last one
(because there are methods below).

```java
    public static Role fromString(String s) {
        if (s == null) {
            throw new IllegalArgumentException("Role is required");
        }
        String norm = s.trim().toUpperCase(java.util.Locale.ROOT)
                       .replace(' ', '_').replace('-', '_');
```
`fromString` converts human-typed text to a Role enum value.
- `.trim()` removes leading/trailing spaces.
- `.toUpperCase(Locale.ROOT)` converts to uppercase using the standard locale
  (so it works correctly in all languages, not just Turkish which has a special İ).
- `.replace(' ', '_')` turns "delivery personnel" into "delivery_personnel".
- `.replace('-', '_')` turns "delivery-personnel" into "delivery_personnel".

```java
        for (Role r : values()) {
            if (r.name().equals(norm)) {
                return r;
            }
        }
```
`values()` returns all enum values as an array. `r.name()` is the exact text
of the enum constant (e.g., `"ADMIN"`). This loop checks if the normalized
input matches any role name.

```java
        if ("DRIVER".equals(norm) || "DELIVERY".equals(norm)) {
            return DELIVERY_PERSONNEL;
        }
        throw new IllegalArgumentException("Unknown role: " + s);
```
Friendly synonyms — someone who types "driver" gets DELIVERY_PERSONNEL instead
of an error. If no match at all, throw an exception.

```java
    public String label() {
        switch (this) {
            case ADMIN:              return "System Admin";
            case DISPATCHER:         return "Dispatcher";
            case CUSTOMER:           return "Customer";
            case DELIVERY_PERSONNEL: return "Delivery Personnel";
            default:                 return name();
        }
    }
```
A pretty display name used in menus and messages.

---

### 6.3 ShipmentStatus.java

**Full path:** `src/com/skyroute/shiptrack/model/ShipmentStatus.java`

**Purpose:** Defines the 4 possible states of a shipment and enforces that
they can only change in the right order.

#### The State Machine

```
PENDING  →  PICKED_UP  →  IN_TRANSIT  →  DELIVERED
   │                                           ↑
   └───────────────────────────────────────────┘
   (dispatcher can also go PENDING → IN_TRANSIT directly)
```

Once DELIVERED, the shipment is frozen. You can't move backwards.

#### Line-by-Line Explanation

```java
public enum ShipmentStatus {
    PENDING, PICKED_UP, IN_TRANSIT, DELIVERED;
```
Four states. Order matters conceptually but Java doesn't automatically enforce transitions.

```java
    public static ShipmentStatus fromString(String s) {
        if (s == null) throw new IllegalArgumentException("Status is required");
        String norm = s.trim().toUpperCase(java.util.Locale.ROOT)
                       .replace(' ', '_').replace('-', '_');
        for (ShipmentStatus st : values()) {
            if (st.name().equals(norm)) return st;
        }
        throw new IllegalArgumentException("Unknown status: " + s);
    }
```
Same tolerant parsing pattern as Role. "in transit", "IN-TRANSIT", "in_transit"
all map to `IN_TRANSIT`.

```java
    public String label() {
        return name().toLowerCase(java.util.Locale.ROOT).replace('_', ' ');
    }
```
`name()` returns `"IN_TRANSIT"`. This method returns `"in transit"` for display.

```java
    public boolean canMoveTo(ShipmentStatus next) {
        if (next == null || next == this) return false;
        switch (this) {
            case PENDING:    return next == PICKED_UP || next == IN_TRANSIT;
            case PICKED_UP:  return next == IN_TRANSIT || next == DELIVERED;
            case IN_TRANSIT: return next == DELIVERED;
            case DELIVERED:  return false;
            default:         return false;
        }
    }
```
This is the **state machine enforcement**. It answers: "Given that I am currently
in state X, is it legal to move to state Y?"

- `DELIVERED` returns `false` — it is a terminal state, no moves allowed.
- A dispatcher cannot revert a delivered package to pending — that move is not listed.

This is a security measure: without this, a driver could mark a delivered package
as "pending" again, hiding that it was delivered.

---

### 6.4 User.java

**Full path:** `src/com/skyroute/shiptrack/model/User.java`

**Purpose:** Stores all the information about one user account.

#### Key Design Decisions

- `username` and `role` are `final` — once set, they cannot change.
  This prevents a customer from somehow promoting themselves to admin.
- The password fields (`salt`, `hash`) are never included in `toString()`.
  If you accidentally print a user object (for debugging), the password
  bytes are not exposed.

#### Line-by-Line Explanation

```java
private final String username;   // immutable: prevents accidental rename
private final Role   role;       // immutable: prevents privilege escalation
private String  salt;            // Base64-encoded random bytes
private String  hash;            // Base64-encoded PBKDF2 output
private boolean locked;          // true if account is locked out
private int     failedAttempts;  // wrong password count
private String  fullName;
private String  idNumber;
private String  contactNumber;
```
Fields. `final` on username and role means the Java compiler will reject any
code that tries to reassign them after the constructor.

```java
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
```
`String.join(separator, values...)` puts the separator between each value.
`Constants.FIELD_SEPARATOR` is `"|"`, so this produces a pipe-separated line
like `admin|ADMIN|abc=|xyz=|false|0|System Administrator|...`.

`nullSafe(s)` returns `""` if `s` is null — prevents the word "null" appearing
in the file.

```java
public static User fromRecord(String line) {
    String[] parts = line.split(Constants.FIELD_SEPARATOR_REGEX, -1);
    if (parts.length != 9) {
        throw new IllegalArgumentException("Bad user record: " + parts.length + " fields");
    }
    return new User(
            parts[0],              // username
            Role.valueOf(parts[1]),// role (enum from string)
            parts[2],              // salt
            parts[3],              // hash
            Boolean.parseBoolean(parts[4]),  // locked
            Integer.parseInt(parts[5]),       // failedAttempts
            parts[6], parts[7], parts[8]     // fullName, idNumber, contactNumber
    );
}
```
`line.split("\\|", -1)` splits the line at every pipe character. The `-1` means
"don't drop trailing empty fields" (important if the last field is blank).

`Role.valueOf("ADMIN")` converts the string back to the `Role.ADMIN` enum value.

```java
@Override
public String toString() {
    // Never include salt or hash — do not disclose credentials
    return String.format("%s [%s] %s lock=%s attempts=%d",
            username, role.name(), fullName, locked, failedAttempts);
}
```
`@Override` means this replaces the default `toString()` inherited from `Object`.
`String.format` works like `printf` in C. The `%s` and `%d` are placeholders.

---

### 6.5 Shipment.java

**Full path:** `src/com/skyroute/shiptrack/model/Shipment.java`

**Purpose:** Stores all information about one package delivery.

#### Line-by-Line Explanation

```java
private static final DateTimeFormatter TS = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
```
`DateTimeFormatter.ISO_LOCAL_DATE_TIME` formats dates as `"2025-05-27T14:30:00"`.
`static final` = one shared instance for the whole class (more efficient than creating a new one every time).

```java
private final String id;
private final String customerUsername;
private String driverUsername;        // empty until dispatcher assigns
private final String description;
private ShipmentStatus status;
private final LocalDateTime createdAt;
```
Note: `status` is NOT final because it changes as the package moves through states.
`createdAt` IS final because a package's creation time never changes.

```java
public static Shipment newRequest(String id, String customerUsername, String description) {
    return new Shipment(id, customerUsername, "", description,
            ShipmentStatus.PENDING, LocalDateTime.now());
}
```
A **factory method** — a static method that creates and returns a new object.
All new shipments start as `PENDING` with no driver assigned (`""`).
`LocalDateTime.now()` captures the current date and time.

```java
public boolean advanceTo(ShipmentStatus next) {
    if (!status.canMoveTo(next)) {
        return false;
    }
    this.status = next;
    return true;
}
```
This method tries to move to the next status. It asks `canMoveTo()` (from
ShipmentStatus) if the move is legal. Returns `true` on success, `false` if illegal.
Callers must check the return value and show an error if it's false.

```java
public String toRecord() {
    return String.join(Constants.FIELD_SEPARATOR,
            id,
            customerUsername,
            driverUsername,
            description.replace('|', '/'),  // sanitize: pipes in description → slashes
            status.name(),
            createdAt.format(TS));
}
```
`.replace('|', '/')` — if someone types `|` in a description, it would break
the file format. This replaces it with `/` as a safety net.

---

### 6.6 InputValidator.java

**Full path:** `src/com/skyroute/shiptrack/util/InputValidator.java`

**Purpose:** Check user input before using it. Reject anything that looks dangerous
or is in the wrong format.

#### Why Input Validation Matters

Without validation, a user could enter:
- A username with `|` in it, breaking the data file.
- A name with a newline `\n`, inserting a fake record into the file.
- A script or command that gets executed if not sanitized.

By validating early and rejecting bad input, we stop problems before they start.

#### Line-by-Line Explanation

```java
private static final Pattern USERNAME_PATTERN =
        Pattern.compile("^[A-Za-z0-9._-]{3,20}$");
```
`Pattern.compile(...)` pre-compiles the regex once. This is more efficient than
compiling it every time we check a username.

The regex says: from start `^` to end `$`, allow letters, digits, dot, underscore,
and dash, between 3 and 20 characters total.

```java
private static final Pattern PHONE_PATTERN =
        Pattern.compile("^\\+?\\d{7,15}$");
```
- `\\+?` — optional `+` at the start (for international format like +962...)
- `\\d{7,15}` — between 7 and 15 digits

```java
private static final Pattern ID_PATTERN =
        Pattern.compile("^\\d{4,15}$");
```
4 to 15 digits only.

```java
private static final Pattern NAME_PATTERN =
        Pattern.compile("^[A-Za-z][A-Za-z ]{1,49}$");
```
Must start with a letter `[A-Za-z]`, then 1 to 49 letters or spaces. Total: 2–50 chars.

```java
public static boolean isValidUsername(String s) {
    return s != null && USERNAME_PATTERN.matcher(s).matches();
}
```
`matcher(s).matches()` returns true if the entire string matches the pattern.
The `s != null &&` part prevents a NullPointerException.

```java
public static boolean isStorageSafe(String s) {
    if (s == null) return false;
    for (int i = 0; i < s.length(); i++) {
        char c = s.charAt(i);
        if (c == '|' || c == '\n' || c == '\r' || c < 0x20) {
            return false;
        }
    }
    return true;
}
```
This scans every character. `c < 0x20` means any ASCII control character
(invisible characters with ASCII codes below 32). These are all rejected.

`allStorageSafe(String... values)` — the `...` means "zero or more strings".
You can call it as `allStorageSafe("alice", "Smith", "12345")`.

---

### 6.7 AuditLogger.java

**Full path:** `src/com/skyroute/shiptrack/util/AuditLogger.java`

**Purpose:** Write a permanent record of every security-relevant event.

#### Why Audit Logging Matters

If someone locks 50 accounts or steals data, an audit log tells you:
- Who did it (the username)
- What they did (LOGIN, REGISTER, LOCK, etc.)
- When they did it (timestamp)
- Whether it succeeded or failed

Without a log, a security incident is invisible until damage is discovered.

#### Line-by-Line Explanation

```java
private static final DateTimeFormatter TS =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
```
Custom date format: year-month-day hour:minute:second. For example: `2025-05-27 14:30:00`.

```java
public static void log(String actor, String action, String result) {
    write("INFO", actor, action, result, null);
}

public static void warn(String actor, String action, String result) {
    write("WARN", actor, action, result, null);
}

public static void error(String message, Throwable t) {
    write("ERROR", "system", "INTERNAL_ERROR", message,
          t == null ? null : t.getClass().getSimpleName() + ": " + t.getMessage());
}
```
Three public methods — simple API. Internally they all call `write`.
`Throwable` is the base class for all Java errors and exceptions.
`t.getClass().getSimpleName()` gets the short class name like `"IOException"`.

```java
private static void write(String level, String actor, String action,
                          String result, String detail) {
    String line = String.join(Constants.FIELD_SEPARATOR,
            LocalDateTime.now().format(TS),
            level,
            clean(actor),
            clean(action),
            clean(result),
            detail == null ? "" : clean(detail))
            + System.lineSeparator();
```
Build the log line. `System.lineSeparator()` gives `\r\n` on Windows or `\n` on Linux —
the right newline for the current OS.

```java
    try {
        Path dir = Paths.get(Constants.DATA_DIR);
        if (!Files.exists(dir)) {
            Files.createDirectories(dir);
        }
        Path log = Paths.get(Constants.AUDIT_LOG);
        Files.write(log, line.getBytes(StandardCharsets.UTF_8),
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    } catch (IOException ioe) {
        System.err.println("[AuditLogger] failed to write log: " + ioe.getMessage());
    }
```
`StandardOpenOption.CREATE` = create the file if it doesn't exist yet.
`StandardOpenOption.APPEND` = add to the end of the file, don't overwrite.
`StandardCharsets.UTF_8` = use Unicode encoding so international characters work.

If writing fails, print to `System.err` (the error stream) but do **not** crash.
The application continues even if logging fails.

```java
private static String clean(String s) {
    if (s == null) return "";
    return s.replace(Constants.FIELD_SEPARATOR, "/")
            .replace('\n', ' ')
            .replace('\r', ' ');
}
```
Replace pipes with slashes and newlines with spaces so the log format is not broken
even if someone injects these characters into their username.

---

### 6.8 ConsoleUI.java

**Full path:** `src/com/skyroute/shiptrack/util/ConsoleUI.java`

**Purpose:** A thin wrapper around Java's `Scanner` to make input/output consistent.

#### Why Not Use Scanner Directly?

If every menu called `scanner.nextLine()` directly, a small change (like adding
input trimming) would need to be done in every menu file. By centralizing it here,
one change fixes everything.

#### Line-by-Line Explanation

```java
public class ConsoleUI {
    private final Scanner scanner;

    public ConsoleUI(Scanner scanner) {
        this.scanner = scanner;
    }
```
The `Scanner` is passed in (injected) rather than created inside. This makes the
class **testable** — in tests you can pass a Scanner that reads from a String
instead of the keyboard.

```java
public String prompt(String label) {
    System.out.print(label);        // print without newline
    String line = scanner.nextLine();
    return line == null ? "" : line.trim();
}
```
`System.out.print` (no `ln`) keeps the cursor on the same line as the label.
`.trim()` removes leading and trailing spaces from what the user types.
If somehow `nextLine()` returns null (rare EOF condition), returns `""` safely.

```java
public int promptInt(String label) {
    while (true) {
        String s = prompt(label);
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException nfe) {
            System.out.println("  Please enter a whole number.");
        }
    }
}
```
Keeps asking until the user types a valid integer. `Integer.parseInt("abc")` throws
`NumberFormatException`, which is caught and results in a friendly retry message.

```java
public char[] promptPassword(String label) {
    if (System.console() != null) {
        return System.console().readPassword(label);
    }
    System.out.print(label);
    String line = scanner.nextLine();
    return line.toCharArray();
}
```
`System.console()` is only available when running in a real terminal (not Eclipse).
When available, `readPassword()` hides what you type (shows `*` or nothing).
When not available (like in Eclipse), we fall back to Scanner — the password is visible.

**Why `char[]` instead of `String`?**
In Java, `String` objects are immutable and stay in memory until the garbage collector
removes them. You cannot force Java to wipe a String. A `char[]` (array of characters)
can be overwritten with zeros: `Arrays.fill(password, '\0')`, removing the password
from memory. This is the reason passwords are handled as `char[]` throughout the app.

---

### 6.9 PasswordHasher.java

**Full path:** `src/com/skyroute/shiptrack/auth/PasswordHasher.java`

**Purpose:** Securely transform a password into a stored hash using PBKDF2-HMAC-SHA-256.

#### The Core Problem This Solves

**You must never store a password as plain text.**

If someone steals `users.dat`, they would know every user's password immediately.
Instead, we store a *hash* — a one-way mathematical transformation of the password.
You can compute the hash from the password, but you cannot reverse it.

When a user logs in, we hash what they type and compare it to the stored hash.
If they match, the password is correct.

#### What Is a Salt?

Without a salt, the hash of `"password123"` is always the same value.
An attacker can pre-compute a huge table of `hash → password` mappings
(called a **rainbow table**) and look up any hash instantly.

A **salt** is a random value added to the password before hashing:
`hash = PBKDF2(password + salt)`.
Because each user gets a unique random salt, the same password produces a
different hash for each user, making rainbow tables useless.

#### What Is PBKDF2?

PBKDF2 (Password-Based Key Derivation Function 2) is a standard algorithm
that applies a hash function (here, SHA-256) repeatedly — 65,536 times.
This makes brute-force attacks 65,536 times slower than a simple hash.

#### Line-by-Line Explanation

```java
public final class PasswordHasher {
    private static final SecureRandom RNG = new SecureRandom();
    private PasswordHasher() { /* utility class */ }
```
`final` class, private constructor = utility class, cannot be instantiated.
`SecureRandom` is Java's cryptographically secure random number generator.
`static final` = one shared instance created once.

```java
public static byte[] newSalt() {
    byte[] salt = new byte[Constants.SALT_LENGTH_BYTES];  // 16 bytes
    RNG.nextBytes(salt);  // fill with random bytes
    return salt;
}
```
Generates 16 random bytes. `RNG.nextBytes(salt)` fills the array with random values
from the OS's cryptographic entropy pool.

```java
public static byte[] derive(char[] password, byte[] salt) throws GeneralSecurityException {
    PBEKeySpec spec = new PBEKeySpec(password, salt,
            Constants.PBKDF2_ITERATIONS, Constants.PBKDF2_KEY_LENGTH);
    try {
        SecretKeyFactory f = SecretKeyFactory.getInstance(Constants.PBKDF2_ALGORITHM);
        return f.generateSecret(spec).getEncoded();
    } finally {
        spec.clearPassword();
    }
}
```
`PBEKeySpec` packages all the PBKDF2 parameters together.
- `password` — the char array to hash
- `salt` — the random bytes
- `65_536` — iteration count
- `256` — output length in bits

`SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")` gets the algorithm from Java's
built-in security library (no external library needed).

`f.generateSecret(spec).getEncoded()` runs PBKDF2 and returns the raw bytes.

`finally { spec.clearPassword(); }` — `clearPassword()` overwrites the password
in memory inside the `PBEKeySpec` object, even if an exception occurred.

```java
public static String[] hashWithNewSalt(char[] password) throws GeneralSecurityException {
    byte[] salt = newSalt();
    byte[] hash = derive(password, salt);
    Base64.Encoder enc = Base64.getEncoder();
    return new String[] { enc.encodeToString(salt), enc.encodeToString(hash) };
}
```
Convenience method. Generates a new salt, hashes the password, then encodes both
as Base64 strings. Returns a 2-element array: `[salt, hash]`.

```java
public static boolean verify(char[] candidate, String saltB64, String hashB64) {
    try {
        byte[] salt     = Base64.getDecoder().decode(saltB64);
        byte[] expected = Base64.getDecoder().decode(hashB64);
        byte[] actual   = derive(candidate, salt);
        return constantTimeEquals(actual, expected);
    } catch (GeneralSecurityException | IllegalArgumentException e) {
        return false;  // Fail securely — any error means "no match"
    }
}
```
Decodes the stored Base64 salt and hash back to bytes, then derives a hash from
the candidate password using the same salt. If they match, the password is correct.

```java
private static boolean constantTimeEquals(byte[] a, byte[] b) {
    if (a == null || b == null || a.length != b.length) return false;
    int diff = 0;
    for (int i = 0; i < a.length; i++) {
        diff |= a[i] ^ b[i];
    }
    return diff == 0;
}
```
**Constant-time comparison** — this is a subtle security feature.

Normal `Arrays.equals` short-circuits: it returns false as soon as it finds the
first mismatch. This means comparing "aaaa" to "baaa" is slightly faster than
comparing "aaaa" to "aaab" (more iterations before a mismatch is found).
An attacker can measure these tiny time differences to guess the hash byte by byte.

This version always loops through *all* bytes. `a[i] ^ b[i]` is XOR — it's 0 only
if the bytes are equal. `diff |= ...` accumulates all differences with OR.
After the loop, `diff == 0` only if every pair matched.
This takes the same amount of time whether the comparison succeeds or fails on byte 1 or byte 32.

---

### 6.10 PasswordPolicy.java

**Full path:** `src/com/skyroute/shiptrack/auth/PasswordPolicy.java`

**Purpose:** Defines and enforces password strength rules. Lets the admin change these
rules at runtime without recompiling the app.

#### Line-by-Line Explanation

```java
public class PasswordPolicy {
    private int minLength;
    private int minUppercase;
    private int minLowercase;
    private int minDigits;
    private int minSpecial;
    private int maxLoginAttempts;
```
Six configurable values. All have defaults set in the constructor.

```java
public PasswordPolicy() {
    this.minLength        = Constants.DEFAULT_MIN_LENGTH;   // 8
    this.minUppercase     = Constants.DEFAULT_MIN_UPPER;    // 1
    this.minLowercase     = Constants.DEFAULT_MIN_LOWER;    // 1
    this.minDigits        = Constants.DEFAULT_MIN_DIGIT;    // 1
    this.minSpecial       = Constants.DEFAULT_MIN_SPECIAL;  // 1
    this.maxLoginAttempts = Constants.DEFAULT_MAX_ATTEMPTS; // 3
}
```
Default constructor — safe defaults from Constants.

```java
public void setMinLength(int v) { this.minLength = clamp(v, 1, 64); }

private static int clamp(int v, int lo, int hi) {
    return Math.max(lo, Math.min(hi, v));
}
```
`clamp` keeps a value within `[lo, hi]`. If an admin types `-5` for min length,
`clamp(-5, 1, 64)` returns `1`. If they type `999`, it returns `64`.
This prevents absurd or malicious values from crashing the app or locking everyone out.

```java
public String describeViolations(char[] password) {
    if (password == null) return "Password is required.";

    int upper = 0, lower = 0, digit = 0, special = 0;

    for (char c : password) {
        if      (Character.isUpperCase(c))  upper++;
        else if (Character.isLowerCase(c))  lower++;
        else if (Character.isDigit(c))      digit++;
        else if (!Character.isWhitespace(c)) special++;
    }
```
Loop over every character and count how many of each type there are.
`!Character.isWhitespace(c)` — anything that's not a letter, digit, or space
is counted as "special" (e.g., `!`, `@`, `#`).

```java
    StringBuilder sb = new StringBuilder();
    if (password.length < minLength)  sb.append("- Need at least ").append(minLength).append(" characters total.\n");
    if (upper   < minUppercase)       sb.append("- Need at least ").append(minUppercase).append(" uppercase letter(s).\n");
    if (lower   < minLowercase)       sb.append("- Need at least ").append(minLowercase).append(" lowercase letter(s).\n");
    if (digit   < minDigits)          sb.append("- Need at least ").append(minDigits).append(" digit(s).\n");
    if (special < minSpecial)         sb.append("- Need at least ").append(minSpecial).append(" special character(s).\n");
    return sb.length() == 0 ? null : sb.toString().trim();
}
```
`StringBuilder` efficiently builds a string by appending.
Returns `null` if no violations (password is acceptable), otherwise a multi-line
string listing all the rules that were broken.

```java
public static PasswordPolicy loadOrDefault() {
    PasswordPolicy p = new PasswordPolicy();         // start with defaults
    Path file = Paths.get(Constants.POLICY_FILE);    // "data/policy.cfg"
    if (!Files.exists(file)) return p;               // no file → use defaults
    try {
        Properties props = new Properties();
        try (var in = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            props.load(in);
        }
        p.minLength = parse(props, "minLength", Constants.DEFAULT_MIN_LENGTH);
        // ... (similar for all 6 fields)
    } catch (IOException ioe) {
        System.err.println("[PasswordPolicy] failed to load: " + ioe.getMessage());
    }
    return p;
}
```
`Properties` is Java's built-in class for `.cfg` / `.properties` files.
`props.load(in)` reads all `key=value` pairs from the file.
Then each field is loaded with `parse()`.

```java
private static int parse(Properties p, String key, int fallback) {
    try {
        return Integer.parseInt(p.getProperty(key, String.valueOf(fallback)));
    } catch (NumberFormatException nfe) {
        return fallback;
    }
}
```
`p.getProperty(key, defaultValue)` reads the value, or uses `defaultValue` if missing.
If the value is not a valid integer (someone edited the file manually and typed "abc"),
catch `NumberFormatException` and use the fallback. Robust against corrupt config files.

```java
public void save() {
    Properties props = new Properties();
    props.setProperty("minLength", String.valueOf(minLength));
    // ... (similar for all 6 fields)
    try {
        Path dir = Paths.get(Constants.DATA_DIR);
        if (!Files.exists(dir)) Files.createDirectories(dir);
        try (var out = Files.newBufferedWriter(Paths.get(Constants.POLICY_FILE), StandardCharsets.UTF_8)) {
            props.store(out, "ShipTrack password policy");
        }
    } catch (IOException ioe) {
        System.err.println("[PasswordPolicy] failed to save: " + ioe.getMessage());
    }
}
```
`props.store(out, comment)` writes all key-value pairs to the file with a comment header.
`Files.createDirectories(dir)` creates the `data/` folder if it doesn't exist.

---

### 6.11 AuthService.java

**Full path:** `src/com/skyroute/shiptrack/auth/AuthService.java`

**Purpose:** Handle login attempts. This is the most security-critical class.

#### The Four Layers of Defense

```
Input arrives at login()
    │
    ▼ Layer 1: Input Validation
Is the username format valid? Is password non-empty?
    │ if bad → return BAD_INPUT immediately
    │
    ▼ Layer 2: User Existence Check
Does this username exist in the database?
    │ if missing → run a dummy hash (timing protection) → return BAD_CREDENTIALS
    │
    ▼ Layer 3: Lockout Check
Is the account locked?
    │ if locked → return ACCOUNT_LOCKED
    │
    ▼ Layer 4: Cryptographic Verification
Does the password's hash match the stored hash?
    │ if mismatch → increment failedAttempts → possibly lock → return BAD_CREDENTIALS
    │
    ▼ SUCCESS
Reset failedAttempts, log the event, return OK + User object
```

#### Key Security Concepts

**Same Error Message**: Whether the username doesn't exist or the password is wrong,
the user sees "Invalid username or password." — not "User not found" or "Wrong password."
This prevents **username enumeration** — an attacker trying random usernames to discover
which ones are registered.

**Timing Attack Mitigation**: If the user doesn't exist, we still run a dummy hash
(`PasswordHasher.verify` with a fake salt and hash). Otherwise, "user not found"
responses would be slightly faster than "wrong password" responses, and an attacker
could tell them apart by measuring milliseconds.

#### Line-by-Line Explanation

```java
public enum AuthOutcome { OK, BAD_CREDENTIALS, ACCOUNT_LOCKED, BAD_INPUT }
```
An enum nested inside the class — it belongs to `AuthService`. Four possible outcomes.

```java
public static final class AuthResult {
    public final AuthOutcome outcome;
    public final User user;          // null unless OK
    public final String message;     // safe to display
    public AuthResult(AuthOutcome o, User u, String m) {
        this.outcome = o; this.user = u; this.message = m;
    }
}
```
A tiny **value class** that groups the result together. `static final class` inside
AuthService means it lives there but can be referenced as `AuthService.AuthResult`.

```java
public AuthService(UserRepository users, PasswordPolicy policy) {
    this.users  = users;
    this.policy = policy;
}
```
**Constructor injection** — AuthService does not create the repository or policy itself.
They are passed in. This is great for testing: in a test, you can pass a fake
repository without touching any real files.

```java
public AuthResult login(String username, char[] password) {
    // Layer 1: input validation
    if (!InputValidator.isValidUsername(username) || password == null || password.length == 0) {
        AuditLogger.warn(safe(username), "LOGIN", "BAD_INPUT");
        return new AuthResult(AuthOutcome.BAD_INPUT, null, "Invalid username or password.");
    }
```
`safe(username)` is a private helper that returns `"(null)"` if username is null —
prevents `AuditLogger.warn(null, ...)` from throwing a NullPointerException in some
edge case.

```java
    // Layer 2: existence check
    User u = users.findByUsername(username);
    if (u == null) {
        PasswordHasher.verify(password,
                "AAAAAAAAAAAAAAAAAAAAAA==",
                "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=");
        AuditLogger.warn(username, "LOGIN", "NO_SUCH_USER");
        return new AuthResult(AuthOutcome.BAD_CREDENTIALS, null,
                "Invalid username or password.");
    }
```
The dummy `verify()` call is there purely for timing. It runs the same expensive
PBKDF2 operation as a real verify, so both paths take similar time.
The fake salt and hash are valid Base64, they just don't match anything real.

```java
    // Layer 3: lockout check
    if (u.isLocked()) {
        AuditLogger.warn(username, "LOGIN", "BLOCKED_LOCKED");
        return new AuthResult(AuthOutcome.ACCOUNT_LOCKED, null,
                "Account is locked. Contact the System Admin.");
    }
```
Note: the lockout check comes AFTER the existence check. If we checked lockout
first, an attacker could use the different error message to confirm a username exists.
By returning `BAD_CREDENTIALS` for non-existent users and `ACCOUNT_LOCKED` for
locked users, we do leak that locked users exist — but this is considered acceptable
since the admin explicitly locked them.

```java
    // Layer 4: cryptographic verification
    boolean match = PasswordHasher.verify(password, u.getSalt(), u.getHash());
    if (!match) {
        u.incrementFailedAttempts();
        if (u.getFailedAttempts() >= policy.getMaxLoginAttempts()) {
            u.setLocked(true);
            AuditLogger.warn(username, "LOGIN", "LOCKED_AFTER_ATTEMPTS");
        } else {
            AuditLogger.warn(username, "LOGIN", "BAD_PASSWORD attempt=" + u.getFailedAttempts());
        }
        users.save(u);
        return new AuthResult(AuthOutcome.BAD_CREDENTIALS, null,
                "Invalid username or password.");
    }

    // Success
    u.resetFailedAttempts();
    users.save(u);
    AuditLogger.log(username, "LOGIN", "OK");
    return new AuthResult(AuthOutcome.OK, u, "Welcome, " + u.getFullName() + ".");
}
```
On wrong password: increment counter, check if it reached the lockout threshold,
save the updated user, return failure. On success: reset counter, save, log, return success with the User object.

```java
public boolean changePassword(User user, char[] newPassword) {
    if (user == null || newPassword == null) return false;
    String violations = policy.describeViolations(newPassword);
    if (violations != null) {
        AuditLogger.warn(user.getUsername(), "CHANGE_PASSWORD", "POLICY_VIOLATION");
        return false;
    }
    try {
        String[] sh = PasswordHasher.hashWithNewSalt(newPassword);
        user.setSaltAndHash(sh[0], sh[1]);
        users.save(user);
        AuditLogger.log(user.getUsername(), "CHANGE_PASSWORD", "OK");
        return true;
    } catch (Exception e) {
        AuditLogger.error("PBKDF2 failed in changePassword", e);
        return false;
    }
}
```
Validates the new password against the current policy. If acceptable, generates
a new salt + hash pair, updates the user, and saves.

---

### 6.12 UserRepository.java

**Full path:** `src/com/skyroute/shiptrack/repository/UserRepository.java`

**Purpose:** Load users from disk into memory at startup, and save changes back
to disk. This is the **persistence layer** for users.

#### Key Design: Atomic Writes

A naive approach to saving would be:
1. Open `users.dat` for writing.
2. Write the data.
3. Close.

If the computer crashes between step 1 and 2, `users.dat` is truncated (empty or partial).
All users are lost.

The **atomic write pattern** used here:
1. Write to `users.tmp` (a temporary file).
2. When the full write succeeds, rename `users.tmp` → `users.dat`.

The rename is atomic on most filesystems — it either completes or it doesn't.
So `users.dat` is always either the old complete file or the new complete file,
never a partial file.

#### Line-by-Line Explanation

```java
private final Path file;
private final Map<String, User> byUsername = new HashMap<>();
```
`Path` is a file path object (better than using a String path directly).
`HashMap<String, User>` is a hash map where keys are usernames and values are User objects.
This is the in-memory store — all users loaded from the file.

```java
public UserRepository() {
    this.file = Paths.get(Constants.USERS_FILE);
    ensureDataDir();
    load();
}
```
Constructor: set the file path, create the `data/` directory if needed, and load users.

```java
public synchronized void load() {
    byUsername.clear();
    if (!Files.exists(file)) {
        bootstrapAdminIfMissing();
        return;
    }
    try {
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        for (String line : lines) {
            if (line.isEmpty()) continue;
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
```
`synchronized` — only one thread at a time.
`byUsername.clear()` — start fresh.
`Files.readAllLines` — reads entire file into a List of Strings.
For each line, parse it as a User. If a line is corrupt (bad format), log a warning
and skip it rather than crashing.
After loading, call `bootstrapAdminIfMissing()` to ensure there's always at least one admin.

```java
private void bootstrapAdminIfMissing() {
    boolean hasAdmin = byUsername.values().stream()
                           .anyMatch(u -> u.getRole() == Role.ADMIN);
    if (hasAdmin) return;
    // create default admin with hashed password
    ...
}
```
`.stream().anyMatch(...)` — Java Streams API. `.stream()` makes the collection
iterable in a functional style. `.anyMatch(condition)` returns true if any element
matches the condition.

This creates the default admin on first run (when `users.dat` doesn't exist).

```java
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
            try { Files.deleteIfExists(tmp); }
            catch (IOException ignore) { ... }
        }
    }
}
```
`Files.createTempFile(dir, prefix, suffix)` creates `users12345678.tmp` in the data folder.
After writing, `Files.move(..., ATOMIC_MOVE)` renames it to `users.dat` atomically.
If anything goes wrong, delete the temp file to avoid orphan temp files piling up.

---

### 6.13 ShipmentRepository.java

**Full path:** `src/com/skyroute/shiptrack/repository/ShipmentRepository.java`

**Purpose:** Same pattern as UserRepository but for shipments.

The design is identical: `HashMap<String, Shipment> byId`, atomic write with temp file,
`synchronized` methods.

#### Unique Method: nextId()

```java
public synchronized String nextId() {
    return String.format("S%04d-%d", byId.size() + 1, System.currentTimeMillis() % 100000);
}
```
`String.format("S%04d-%d", n, m)` — `%04d` formats an integer with leading zeros
to 4 digits. So shipment #1 becomes `"S0001-"` + a 5-digit timestamp suffix.
Example: `"S0001-12345"`.

`System.currentTimeMillis() % 100000` takes the last 5 digits of the current
time in milliseconds. Combined with the count, this makes duplicate IDs very unlikely.

---

### 6.14 App.java

**Full path:** `src/com/skyroute/shiptrack/App.java`

**Purpose:** The entry point. `main()` is here. Wires all components together and
shows the top-level menu.

#### Line-by-Line Explanation

```java
public static void main(String[] args) {
    try {
        new App().runMainLoop();
    } catch (Throwable t) {
        AuditLogger.error("Fatal error in main", t);
        System.err.println("A fatal error occurred. See data/audit.log for details.");
    }
}
```
`public static void main(String[] args)` — Java always looks for this exact signature
as the starting point. `String[] args` is for command-line arguments (not used here).

Wrapping in `try/catch (Throwable t)` catches *everything* — even `Error` subclasses
like `OutOfMemoryError`. This prevents the JVM from dumping a long stack trace
at the user; instead it shows a friendly message and logs the technical details.

```java
private void runMainLoop() {
    UserRepository users         = new UserRepository();
    ShipmentRepository shipments = new ShipmentRepository();
    PasswordPolicy policy        = PasswordPolicy.loadOrDefault();
    AuthService auth             = new AuthService(users, policy);
    ConsoleUI io                 = new ConsoleUI(new Scanner(System.in));
```
**Dependency wiring** — all major objects are created here and passed to whatever
needs them. This is the **Constructor Injection** pattern:

- `UserRepository` and `ShipmentRepository` → created first (they load files).
- `PasswordPolicy` → loaded from `data/policy.cfg` or default values.
- `AuthService` → given the repository and policy it needs.
- `ConsoleUI` → wraps a `Scanner` reading from `System.in` (keyboard).

```java
    while (true) {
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
```
`while (true)` — infinite loop that keeps showing the menu until the user chooses 0.
`switch` statement — jumps to the matching `case`. `break` exits the switch.
`return` exits the method, ending the program.

```java
private void doLogin(...) {
    String username = io.prompt("Username: ");
    char[] password = io.promptPassword("Password: ");

    AuthService.AuthResult result = auth.login(username, password);
    if (password != null) {
        java.util.Arrays.fill(password, '\0');  // wipe password from memory
    }

    io.println(result.message);
    if (result.outcome != AuthService.AuthOutcome.OK) {
        return;
    }

    // Role-based dispatch — Least Privilege in action
    User u = result.user;
    switch (u.getRole()) {
        case ADMIN:              new AdminMenu(io, u, users, policy, auth).run(); break;
        case DISPATCHER:         new DispatcherMenu(io, u, users, shipments).run(); break;
        case CUSTOMER:           new CustomerMenu(io, u, users, shipments).run(); break;
        case DELIVERY_PERSONNEL: new DriverMenu(io, u, shipments).run(); break;
    }
}
```
`Arrays.fill(password, '\0')` — overwrite the password char array with null bytes
immediately after use. This limits how long the password stays in RAM.

**Role-based dispatch** — after login, we create the menu that matches the user's role.
A Customer object can only ever reach `CustomerMenu` — they literally cannot
reach `AdminMenu`'s code because it is never instantiated for them.

```java
private void doRegisterCustomer(...) {
    String username = io.prompt("Choose a username: ");
    if (!InputValidator.isValidUsername(username)) { io.error("Invalid username."); return; }
    if (users.exists(username)) { io.error("Username already taken."); return; }

    String fullName = io.prompt("Full name: ");
    if (!InputValidator.isValidName(fullName)) { io.error("Invalid name."); return; }
    // ... similarly for ID and phone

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
        if (pwd != null) java.util.Arrays.fill(pwd, '\0');
    }
}
```
The `finally` block wipes the password even if an exception occurred in the `try` block.
This is important — without `finally`, a hash failure would leave the password in memory.

---

### 6.15 AdminMenu.java

**Full path:** `src/com/skyroute/shiptrack/ui/AdminMenu.java`

**Purpose:** The menu for admin users. All admin operations live here.

#### Operations Available to Admin

1. **Register new dispatcher** — creates a DISPATCHER account.
2. **Register new delivery personnel** — creates a DELIVERY_PERSONNEL account.
3. **Remove dispatcher / delivery personnel** — deletes an account.
4. **Define password policy** — change the strength rules.
5. **Define max login attempts** — change the lockout threshold.
6. **Lock account** — manually lock any user.
7. **Unlock account** — manually unlock any user.
8. **List all users** — see all accounts.
9. **Change my password** — change admin's own password.

#### Line-by-Line Explanation

```java
public void run() {
    // Force password change if still using the default password
    if (PasswordHasher.verify(Constants.DEFAULT_ADMIN_PASSWORD.toCharArray(),
            currentAdmin.getSalt(), currentAdmin.getHash())) {
        io.println("You must change the password before continuing.");
        forcePasswordChange();
    }
```
On first login, the admin still has `Admin@123`. We verify this by checking if
the default password matches the stored hash. If yes, force a change before
letting them use the menu. This is **Defense in Depth** — the default password
is hashed (not stored as plaintext), AND the admin is forced to change it.

```java
private void removeStaff() {
    String username = io.prompt("Username to remove: ");
    ...
    if (u.getRole() == Role.ADMIN || u.getRole() == Role.CUSTOMER) {
        io.error("Brief allows removing only Dispatchers and Delivery Personnel.");
        return;
    }
```
Security restriction: admins cannot remove other admins or customers.
This prevents an admin from locking everyone out by deleting other admins.

```java
private void lockAccount(boolean lock) {
    String username = io.prompt("Username: ");
    User u = users.findByUsername(username);
    if (u == null) { io.error("No such user."); return; }
    u.setLocked(lock);
    if (!lock) u.resetFailedAttempts();  // also reset counter on unlock
    users.save(u);
    AuditLogger.log(currentAdmin.getUsername(), lock ? "LOCK_ACCOUNT" : "UNLOCK_ACCOUNT", username);
}
```
`lock ? "LOCK_ACCOUNT" : "UNLOCK_ACCOUNT"` — ternary operator.
If `lock` is true, use `"LOCK_ACCOUNT"`, otherwise use `"UNLOCK_ACCOUNT"`.
When unlocking, also reset the failed attempts counter, otherwise the account
would immediately re-lock on the next wrong password.

---

### 6.16 DispatcherMenu.java

**Full path:** `src/com/skyroute/shiptrack/ui/DispatcherMenu.java`

**Purpose:** The menu for dispatcher users.

#### Operations

1. **Assign delivery to driver** — link a shipment to a driver username.
2. **Update delivery status** — move a shipment to a new state.
3. **View all shipments** — see everything.
4. **View / update my profile** — change own name and phone.

#### Key Security: Role Check on Assign

```java
private void assignDelivery() {
    Shipment s = shipments.findById(shipId);
    if (s == null) { io.error("No such shipment."); return; }

    User d = users.findByUsername(driver);
    if (d == null || d.getRole() != Role.DELIVERY_PERSONNEL) {
        io.error("That user is not a delivery person.");
        return;
    }
    s.assignDriver(driver);
```
A dispatcher cannot assign a shipment to an admin or another dispatcher.
`d.getRole() != Role.DELIVERY_PERSONNEL` enforces this.

#### Key Security: Status Restriction

```java
if (next == ShipmentStatus.PICKED_UP) {
    io.error("Dispatchers cannot set 'picked up' (driver-only state).");
    return;
}
```
Only drivers can set `PICKED_UP`. Dispatchers are blocked even though the
state machine would technically allow it. This enforces the business rule.

---

### 6.17 CustomerMenu.java

**Full path:** `src/com/skyroute/shiptrack/ui/CustomerMenu.java`

**Purpose:** The menu for customers.

#### Operations

1. **Create shipment request** — add a new shipment.
2. **Track my shipments** — see only their own shipments.
3. **View / update my profile** — change name and phone.

#### Key Security: Data Isolation

```java
private void trackMine() {
    List<Shipment> mine = shipments.findByCustomer(me.getUsername());
```
A customer only sees shipments where `customerUsername` matches their username.
They cannot see other customers' packages. This is **Least Privilege** at the data level.

#### Key Security: Description Validation

```java
private void createShipment() {
    String desc = io.prompt("Package description: ");
    if (!InputValidator.isStorageSafe(desc) || desc.isEmpty() || desc.length() > 200) {
        io.error("...");
        return;
    }
```
The description is free text, so we can't restrict it to letters and digits.
Instead, we check that it doesn't contain our field separator `|` or newlines
(which would corrupt the file) and that it's under 200 characters.

---

### 6.18 DriverMenu.java

**Full path:** `src/com/skyroute/shiptrack/ui/DriverMenu.java`

**Purpose:** The menu for delivery drivers.

#### Operations

1. **View my assigned deliveries** — see only shipments assigned to them.
2. **Update status of a delivery** — mark as picked up, in transit, or delivered.

#### Key Security: Assignment Check

```java
private void updateStatus() {
    Shipment s = shipments.findById(shipId);
    if (s == null) { io.error("No such shipment."); return; }

    // IMPORTANT: driver can only update their own shipments
    if (!me.getUsername().equals(s.getDriverUsername())) {
        io.error("That shipment is not assigned to you.");
        AuditLogger.warn(me.getUsername(), "UPDATE_STATUS", "DENIED " + shipId);
        return;
    }
```
A driver cannot update a shipment assigned to a different driver.
`me.getUsername().equals(s.getDriverUsername())` — checks the logged-in user's
username against the shipment's assigned driver.
This unauthorized attempt is also **logged as a warning** — potential security event.

```java
    if (next == ShipmentStatus.PENDING) {
        io.error("Drivers cannot revert to 'pending'.");
        return;
    }
```
Drivers also cannot revert a shipment to PENDING. They can only move it forward:
PENDING → PICKED_UP → IN_TRANSIT → DELIVERED.

---

## 7. Test Files

### What Is JUnit?

JUnit is a Java testing framework. A **test** is a small method that:
1. Calls some code with specific inputs.
2. Checks that the output matches what you expect.
3. Passes (green) if it matches, fails (red) if it doesn't.

```java
@Test
void verifyReturnsTrueForOriginalPassword() throws Exception {
    char[] pwd = "GoodSecret#1".toCharArray();
    String[] sh = PasswordHasher.hashWithNewSalt(pwd);
    assertTrue(PasswordHasher.verify("GoodSecret#1".toCharArray(), sh[0], sh[1]));
}
```
`@Test` tells JUnit this method is a test case.
`assertTrue(condition)` — the test passes if `condition` is true, fails otherwise.
`assertFalse(condition)` — passes if `condition` is false.
`assertEquals(expected, actual)` — passes if both values are equal.
`assertNotNull(value)` — passes if `value` is not null.

### Test Classes Summary

| Test Class | What It Tests |
|-----------|--------------|
| `PasswordHasherTest.java` | Hashing: salt randomness, correct verify, wrong password, corrupt input |
| `PasswordPolicyTest.java` | Policy enforcement: each rule type, clamp behavior |
| `AuthServiceTest.java` | Login flow: success, wrong password, lockout, account locked |
| `ShipmentTest.java` | State machine: legal transitions, illegal transitions, serialization |
| `InputValidatorTest.java` | Validation: valid/invalid usernames, phones, storage-safe strings |

---

## 8. Security Principles Used — Explained Simply

### 8.1 Defense in Depth

> "Don't rely on a single protection. Add multiple layers."

In ShipTrack:
- **Layer 1:** Input Validation (reject bad input at the door).
- **Layer 2:** Role-based access (customer menus never reach admin code).
- **Layer 3:** Cryptographic password storage (hash, not plaintext).
- **Layer 4:** Account lockout (limit brute-force attempts).
- **Layer 5:** Audit logging (detect attacks after the fact).

If one layer fails, the others still protect.

### 8.2 Least Privilege

> "Give each user only the access they actually need."

After login, App.java routes each user to *their* menu only. A customer
literally cannot reach `AdminMenu` — it is never instantiated for them.
A driver can only update *their* shipments.

### 8.3 Fail Securely

> "When something goes wrong, default to rejection, not acceptance."

In `PasswordHasher.verify()`:
```java
} catch (GeneralSecurityException | IllegalArgumentException e) {
    return false;  // any error = credentials do not match
}
```
If the crypto library throws an exception, we return `false` (login denied),
not `true` (login allowed). The safe failure is denial.

### 8.4 Information Disclosure Mitigation

> "Don't reveal more information than necessary."

- Login always returns "Invalid username or password" — never "User not found"
  or "Wrong password" (which would confirm the username exists).
- `User.toString()` never includes the salt or hash.
- The audit log is the only place where detailed failure reasons appear.

### 8.5 Non-Repudiation (Audit Logging)

> "Make sure people can't deny that they did something."

Every login, registration, status change, and policy update is recorded in
`audit.log` with a timestamp and username. If a dispute arises, the log provides evidence.

### 8.6 Constant-Time Comparison

> "Don't let timing differences leak secret information."

The `constantTimeEquals` method in `PasswordHasher` always loops through all bytes,
regardless of where a mismatch occurs. This prevents timing side-channel attacks.

### 8.7 Parameter-Driven Design

> "Don't hard-code numbers. Put them in one configurable place."

`Constants.java` holds all numbers and paths. `PasswordPolicy` holds configurable
rules that can be changed at runtime. This means security parameters can be tightened
without recompiling the code.

---

## 9. Data Flow Walkthrough

### Scenario: Customer logs in and creates a shipment

**Step 1 — App.java** shows the welcome menu. User types `1` (Login).

**Step 2 — App.java `doLogin()`** prompts for username and password.
Suppose user types `alice` and `Alice@123`.

**Step 3 — AuthService.login()** is called with `("alice", ['A','l','i','c','e','@','1','2','3'])`.

**Step 4 — Layer 1** — `InputValidator.isValidUsername("alice")` returns `true`.
Password array is non-null and non-empty. Passes.

**Step 5 — Layer 2** — `users.findByUsername("alice")` queries the in-memory HashMap.
Finds the User object loaded from `users.dat`. Not null. Passes.

**Step 6 — Layer 3** — `u.isLocked()` returns `false`. Passes.

**Step 7 — Layer 4** — `PasswordHasher.verify(['A','l','i','c','e','@','1','2','3'], alice's salt, alice's hash)`.
Runs PBKDF2 65,536 iterations. Result matches stored hash. `match = true`.

**Step 8** — `u.resetFailedAttempts()`, `users.save(u)` (persists the 0 count),
`AuditLogger.log("alice", "LOGIN", "OK")`.

**Step 9 — App.java** receives `AuthResult{outcome=OK, user=alice, message="Welcome, Alice Smith."}`.
Prints the welcome message, then because `alice.getRole() == CUSTOMER`, creates
`new CustomerMenu(io, alice, users, shipments).run()`.

**Step 10 — CustomerMenu.run()** shows the customer menu. User types `1` (Create shipment).

**Step 11 — CustomerMenu.createShipment()** — user types `"Fragile glassware"`.
`InputValidator.isStorageSafe("Fragile glassware")` returns `true` (no pipes or newlines).
Length is 18, under 200. Passes.

**Step 12** — `shipments.nextId()` generates `"S0001-12345"`.
`Shipment.newRequest("S0001-12345", "alice", "Fragile glassware")` creates a shipment
with status `PENDING` and `createdAt = now()`.

**Step 13** — `shipments.save(s)` adds it to the in-memory map and calls `persistAll()`.
`persistAll()` writes all shipments to `data/shipments.tmp`, then renames to `data/shipments.dat`.

**Step 14** — `AuditLogger.log("alice", "CREATE_SHIPMENT", "S0001-12345")` appends a line
to `data/audit.log`.

**Step 15** — "Created shipment S0001-12345 (status: pending)." is printed.

---

## 10. Glossary

| Term | Meaning |
|------|---------|
| **Algorithm** | A step-by-step procedure. PBKDF2 is a hashing algorithm. |
| **Atomic** | Happens completely or not at all — never partially. |
| **Authentication** | Verifying who you are (login). |
| **Authorization** | Deciding what you're allowed to do after login (roles). |
| **Base64** | Encoding raw bytes as printable text. |
| **Brute force** | Trying every possible password until one works. |
| **char[]** | Array of characters. Used for passwords because it can be wiped from memory. |
| **Clamp** | Keep a value between a minimum and maximum. `clamp(200, 1, 64) = 64`. |
| **Constant-time** | An operation that takes the same time regardless of input (prevents timing attacks). |
| **Constructor injection** | Passing dependencies into a constructor rather than creating them inside. |
| **enum** | A type that can only be one of a fixed set of named values. |
| **Exception** | An error that disrupts normal program flow. |
| **Factory method** | A static method that creates and returns a new object. |
| **final** | Cannot be changed (field) or extended (class). |
| **HashMap** | A data structure for fast lookup by key. `map.get("alice")` is instant. |
| **Hash** | A one-way mathematical function. Easy to compute, impossible to reverse. |
| **Information Disclosure** | Accidentally revealing sensitive data (e.g., telling an attacker which usernames exist). |
| **Iteration count** | How many times PBKDF2 applies SHA-256. Higher = slower to brute-force. |
| **Least Privilege** | Only grant the access that's actually needed. |
| **Mutex** | A lock preventing two threads from running the same code simultaneously (`synchronized`). |
| **null** | The absence of a value. `null != ""` — null means "no object", empty string is still a string. |
| **OWASP** | Open Web Application Security Project. A standards organization for security best practices. |
| **Package** | A namespace/folder grouping related classes. |
| **PBKDF2** | Password-Based Key Derivation Function 2. The standard hashing algorithm used here. |
| **Persistence** | Saving data so it survives after the program closes. |
| **Primitive** | Basic Java types: `int`, `boolean`, `char`, `byte`. Not objects. |
| **Rainbow table** | A pre-computed table of common hashes used to reverse hash → password. Defeated by salting. |
| **Regex** | Regular Expression. A pattern for matching strings. |
| **Repository** | A class responsible for storing and retrieving one type of entity. |
| **Salt** | Random bytes added to a password before hashing. Makes each user's hash unique. |
| **SecureRandom** | Java's cryptographically safe random number generator. |
| **SHA-256** | Secure Hash Algorithm 256-bit. The inner function used by PBKDF2. |
| **Stack trace** | The list of method calls that led to an error. Useful for debugging, scary for users. |
| **State machine** | A system that can be in exactly one of several states, with rules for transitions. |
| **static** | Belongs to the class, not to any instance. |
| **String** | A sequence of characters. Immutable in Java (can't be modified, only replaced). |
| **synchronized** | Only one thread may execute this method at a time. |
| **Terminal** | Another word for command line / console — a text-only interface. |
| **Timing attack** | Measuring how long an operation takes to infer secret information. |
| **toCharArray()** | Converts a String to a char[]. |
| **Utility class** | A class with only static methods and no instances. `Constants`, `InputValidator`, `AuditLogger`. |
| **valueOf()** | Converts a String to an enum value: `Role.valueOf("ADMIN")` → `Role.ADMIN`. |

---

