package com.skyroute.shiptrack.repository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.skyroute.shiptrack.model.Shipment;
import com.skyroute.shiptrack.util.AuditLogger;
import com.skyroute.shiptrack.util.Constants;

/**
 * Loads, saves and queries shipments from {@code data/shipments.dat}.
 *
 * <p>Same atomic-write design as {@link UserRepository}.  Quality
 * principle (Ch. 2 — Reusability): the two repositories share the same
 * pattern; if we needed a third store we would extract a helper.  We do
 * not extract one yet (Keep It Simple — only refactor when there is a
 * second instance).
 */
public class ShipmentRepository {

    private final Path file;
    private final Map<String, Shipment> byId = new HashMap<>();

    public ShipmentRepository() {
        this.file = Paths.get(Constants.SHIPMENTS_FILE);
        ensureDir();
        load();
    }

    private void ensureDir() {
        try {
            Path dir = Paths.get(Constants.DATA_DIR);
            if (!Files.exists(dir)) {
				Files.createDirectories(dir);
			}
        } catch (IOException e) {
            AuditLogger.error("Cannot create data dir", e);
        }
    }

    public synchronized void load() {
        byId.clear();
        if (!Files.exists(file)) {
			return;
		}
        try {
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                if (line.isEmpty()) {
					continue;
				}
                try {
                    Shipment s = Shipment.fromRecord(line);
                    byId.put(s.getId(), s);
                } catch (RuntimeException re) {
                    AuditLogger.warn("system", "LOAD_SHIPMENT", re.getMessage());
                }
            }
        } catch (IOException ioe) {
            AuditLogger.error("Failed to read shipments file", ioe);
        }
    }

    public synchronized Shipment findById(String id) {
        return byId.get(id);
    }

    public synchronized List<Shipment> findAll() {
        List<Shipment> list = new ArrayList<>(byId.values());
        list.sort((a, b) -> a.getId().compareTo(b.getId()));
        return Collections.unmodifiableList(list);
    }

    public synchronized List<Shipment> findByCustomer(String customerUsername) {
        List<Shipment> out = new ArrayList<>();
        for (Shipment s : byId.values()) {
            if (s.getCustomerUsername().equals(customerUsername)) {
				out.add(s);
			}
        }
        return out;
    }

    public synchronized List<Shipment> findByDriver(String driverUsername) {
        List<Shipment> out = new ArrayList<>();
        for (Shipment s : byId.values()) {
            if (driverUsername.equals(s.getDriverUsername())) {
				out.add(s);
			}
        }
        return out;
    }

    /** Generate a short, file-friendly ID for new shipments. */
    public synchronized String nextId() {
        // Count + timestamp suffix is unique enough for a single-process
        // console app and produces sortable IDs.
        return String.format("S%04d-%d", byId.size() + 1, System.currentTimeMillis() % 100000);
    }

    public synchronized void save(Shipment s) {
        byId.put(s.getId(), s);
        persistAll();
    }

    private void persistAll() {
        Path tmp = null;
        try {
            tmp = Files.createTempFile(Paths.get(Constants.DATA_DIR), "shipments", ".tmp");
            List<String> lines = new ArrayList<>();
            for (Shipment s : byId.values()) {
				lines.add(s.toRecord());
			}
            Files.write(tmp, lines, StandardCharsets.UTF_8);
            Files.move(tmp, file,
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException ioe) {
            AuditLogger.error("Failed to persist shipments", ioe);
            if (tmp != null) {
            	
            	try {
            	    Files.deleteIfExists(tmp);
            	} catch (IOException ignore) {
            	    System.err.println("[Cleanup] Could not delete temp file: " + ignore.getMessage());
            	}

            }
        }
    }
}
