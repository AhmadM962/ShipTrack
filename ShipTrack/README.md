# ShipTrack — Secure Coding 00203420

A Java console application built for Al-Hussein Technical University's
Secure Coding course (assignment brief: SkyRoute Solutions). It supports
four user roles, secure cryptographic login, configurable password and
lockout policies, file-based persistence, and an audit log.

---

## 1. Prerequisites

You need:

| Tool | Version | Notes |
|---|---|---|
| Eclipse IDE for Java Developers | 2024-03 or newer | https://www.eclipse.org/downloads/ |
| Java JDK | 17 or 21 | Download from Adoptium (https://adoptium.net) |
| Git | any recent | https://git-scm.com/ |
| Microsoft Threat Modeling Tool | latest | Windows-only — needed for Q4-Q6 |
| PMD | 7.x | https://pmd.github.io/ — needed for Q11 |

JUnit 5 is bundled with Eclipse — no separate download needed.

---

## 2. Importing the project into Eclipse (5 minutes)

1. Open Eclipse and choose any workspace folder.
2. **File → Import… → General → Existing Projects into Workspace → Next**.
3. **Select root directory:** browse to the folder containing this
   project (the folder named `ShipTrack` that contains `.project`,
   `src/`, `test/`).
4. The project should appear in the list with a tick beside it. Click
   **Finish**.
5. Eclipse will compile automatically. The Project Explorer should show:
   ```
   ShipTrack
   ├── src               (4 packages)
   ├── test              (4 packages)
   ├── data              (created at first run)
   ├── JRE System Library
   └── JUnit 5
   ```

If you see red error markers on `org.junit.jupiter.*` imports, right-click
the project → **Build Path → Add Libraries… → JUnit → JUnit 5 → Finish**.

---

## 3. Running the application

1. In Project Explorer, navigate to `src/com/skyroute/shiptrack/App.java`.
2. Right-click → **Run As → Java Application**.
3. The console panel at the bottom of Eclipse becomes interactive. On
   the very first run, the application creates `data/users.dat` and a
   default admin account. The credentials are printed on screen:
   ```
   Default admin (first run only): admin / Admin@123
   ```
4. Choose **1) Login**, log in as `admin / Admin@123`, and you will be
   forced to change the password before the menu unlocks. This
   demonstrates the **Defense in Depth** principle.

After that, use the menus to register dispatchers, drivers, and
customers, create shipments, and exercise the full role flow.

> **Note (Eclipse console limitation):** Java's `System.console()`
> returns `null` inside Eclipse, so passwords are echoed to the screen.
> Outside Eclipse (when you run the JAR from a real terminal) the
> password is hidden. This is mentioned in the report and is not a bug.

---

## 4. Running the JUnit tests

1. In Project Explorer, expand `test/com/skyroute/shiptrack`.
2. Right-click on the **`test` source folder** itself (or on any
   individual test class) → **Run As → JUnit Test**.
3. The JUnit view opens. You should see **34 tests, all green**.

The full set of tests (5 classes):

| Class | Tests | Coverage |
|---|---|---|
| `auth.PasswordHasherTest` | 6 | PBKDF2 hashing (salt randomness, verify, fail-secure) |
| `auth.PasswordPolicyTest` | 8 | Every policy rule + clamp behaviour |
| `auth.AuthServiceTest` | 7 | Login flow, lockout, password change |
| `model.ShipmentTest` | 6 | Status state machine, serialisation |
| `util.InputValidatorTest` | 7 | Username, phone, storage-safe checks |

Take a screenshot of the green JUnit view for the report (Q9).

---

## 5. Running the fuzz tests

These are **standalone Java applications**, not JUnit tests. The brief's
Q10 deliverable is the fuzz test code plus the project JAR.

1. **LoginFuzzer**:
   - Right-click `test/com/skyroute/shiptrack/fuzz/LoginFuzzer.java`
   - **Run As → Java Application**.
   - It runs 200,000 iterations by default and prints a summary.
   - To run more iterations, use **Run → Run Configurations… →
     Arguments → Program arguments** and type a number (e.g. `1000000`).

2. **PolicyFuzzer**:
   - Same procedure, on `PolicyFuzzer.java`.

You should see `RESULT: PASS — no crashes, no unexpected logins` (or
similar). Take screenshots for the report (Q10).

---

## 6. Building the JAR (for submission)

1. Right-click the `ShipTrack` project → **Export… → Java → Runnable
   JAR file → Next**.
2. **Launch configuration:** `App - ShipTrack` (this only appears after
   you've successfully run the app at least once).
3. **Export destination:** browse to a folder and name the file
   `shiptrack-1.0.jar`.
4. **Library handling:** select
   *"Extract required libraries into generated JAR"*.
5. Click **Finish**.

To verify the JAR works, double-click it (Windows) or run from a
terminal: `java -jar shiptrack-1.0.jar`. This file goes to the
submission portal alongside the fuzz test source.

---

## 7. PMD code review (Q11)

1. Download PMD 7.x from https://pmd.github.io.
2. Extract to a folder, e.g. `C:\pmd-bin-7.x.x`.
3. Open Command Prompt / Terminal in the project root and run:
   ```
   pmd check -d src/main/java -R rulesets/java/quickstart.xml -f text
   ```
   For this project (because the source folder is `src` not
   `src/main/java`):
   ```
   pmd check -d src -R rulesets/java/quickstart.xml -f text
   ```
4. Take a screenshot of the output for the report.
5. (Eclipse alternative) Install the PMD plugin via
   **Help → Eclipse Marketplace → search "PMD" → install**.
   Then right-click the project → **PMD → Check Code**. Screenshot
   the Problems / PMD view.

---

## 8. Code versioning (D3)

The project includes a `.gitignore` that excludes `bin/`, `data/`, and
IDE folders. From the project root:

```bash
git init
git add .
git commit -m "feat: initial ShipTrack secure coding project"
git branch -M main
git remote add origin https://github.com/<your-username>/shiptrack.git
git push -u origin main
```

Take a wide screenshot of the terminal showing `git status`, `git log
--oneline`, and `git push` output for the report.

---

## 9. Threat modeling (Q4-Q6)

The Microsoft Threat Modeling Tool only runs on Windows. Steps:

1. Install from https://aka.ms/threatmodelingtool.
2. **File → New → Blank Template (or "SDL TM Knowledge Base v4.x")**.
3. Build the data flow diagram:
   - **External entities (rectangle):** Customer, Dispatcher, Driver,
     Admin.
   - **Processes (circle):** Login Service, Shipment Service, Profile
     Service, Admin Service.
   - **Data stores (parallel lines):** users.dat, shipments.dat,
     audit.log, policy.cfg.
   - **Data flows (arrow):** connect each external entity to the
     services it touches; connect each service to its store.
   - **Trust boundaries (dashed line):** "Console boundary" between
     external entities and the application; "File-system boundary"
     between processes and data stores.
4. Save as `ShipTrack.tm7`.
5. **View → Analysis View** to see auto-generated STRIDE threats. For
   each threat, set **Status = Mitigated** and write a one-line
   mitigation referencing the actual code (e.g. "PBKDF2 + salt — see
   PasswordHasher.java" for spoofing).
6. **Reports → Create Full Report → Save** — produces an HTML file.
7. The `.tm7` and `.html` files are the Q4 + Q5 + Q6 deliverables.

If a STRIDE category has fewer than 10 threats, right-click in Analysis
View → **Add Threat** and write a custom one (e.g. "Insider exports
users.dat to disclose hashed credentials" for Information Disclosure).

---

## 10. Project layout

```
ShipTrack/
├── README.md                       (this file)
├── .project, .classpath            (Eclipse import)
├── .gitignore
├── shiptrack-1.0.jar               (built artefact)
├── src/com/skyroute/shiptrack/
│   ├── App.java                    main + role dispatcher
│   ├── auth/
│   │   ├── AuthService.java        login + lockout (Defense in Depth)
│   │   ├── PasswordHasher.java     PBKDF2 (Q1 evidence)
│   │   └── PasswordPolicy.java     policy + persistence (Q2 evidence)
│   ├── model/
│   │   ├── Role.java
│   │   ├── ShipmentStatus.java     enforced state machine
│   │   ├── User.java
│   │   └── Shipment.java
│   ├── repository/
│   │   ├── UserRepository.java     atomic file writes (Reliability)
│   │   └── ShipmentRepository.java
│   ├── ui/
│   │   ├── AdminMenu.java          admin operations (Least Privilege)
│   │   ├── DispatcherMenu.java
│   │   ├── CustomerMenu.java
│   │   └── DriverMenu.java
│   └── util/
│       ├── Constants.java          all magic numbers (parameter-driven)
│       ├── AuditLogger.java        non-repudiation
│       ├── ConsoleUI.java
│       └── InputValidator.java     defence-in-depth input checks
├── test/com/skyroute/shiptrack/
│   ├── auth/
│   │   ├── PasswordHasherTest.java
│   │   ├── PasswordPolicyTest.java
│   │   └── AuthServiceTest.java
│   ├── model/
│   │   └── ShipmentTest.java
│   ├── util/
│   │   └── InputValidatorTest.java
│   └── fuzz/
│       ├── LoginFuzzer.java
│       └── PolicyFuzzer.java
└── data/                           (created at first run)
    ├── users.dat
    ├── shipments.dat
    ├── policy.cfg
    └── audit.log
```

---

## 11. Mapping to assignment criteria

| Criterion | Where it shows up |
|---|---|
| **P1** Quality principles | `Constants.java`, `ShipmentStatus.canMoveTo` |
| **P2** Security principles | `PasswordHasher`, `AuthService`, role-based menus |
| **P3** Patterns | Constructor injection in `App.java`; repository pattern |
| **P4** DFD | `ShipTrack.tm7` (separate deliverable) |
| **P5** Secure feature | `AuthService.login` flow |
| **P6** Cryptography | `PasswordHasher` (PBKDF2-HMAC-SHA-256) |
| **P7** User-satisfaction testing | Q7 in the report |
| **P8** Security testing methods | Q8 in the report |
| **M1** Benefits of principles | Q1 + Q2 in the report |
| **M2** DFD threat analysis | STRIDE threats in `.tm7` |
| **M3** Quality design | Section in report citing this code |
| **M4** Quality testing | JUnit suite + Q9 test plan |
| **D1** Mitigate threats | Mitigation field on every STRIDE threat |
| **D2** Security design | Q1 in the report |
| **D3** Versioning | Git CLI screenshot in report |
| **D4** Security testing | LoginFuzzer + PolicyFuzzer + Q10 |
| **D5** Code review | PMD screenshots + Q11 |
