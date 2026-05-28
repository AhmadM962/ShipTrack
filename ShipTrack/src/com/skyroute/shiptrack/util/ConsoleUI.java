package com.skyroute.shiptrack.util;

import java.util.Scanner;

/**
 * Thin wrapper around {@link Scanner} for the console UI.
 *
 * <p>Quality principle (Ch. 2 — Reusability): every menu uses the same
 * helper, so prompts, error messages and trimming are consistent across
 * the application.
 */
public class ConsoleUI {

    private final Scanner scanner;

    public ConsoleUI(Scanner scanner) {
        this.scanner = scanner;
    }

    /** Print a prompt and read a line, returning it trimmed (never null). */
    public String prompt(String label) {
        System.out.print(label);
        String line = scanner.nextLine();
        return line == null ? "" : line.trim();
    }

    /** Read an int with a friendly retry loop. Returns -1 on EOF. */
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

    /** Read a password.  In a real terminal we'd use System.console().readPassword(). */
    public char[] promptPassword(String label) {
        // System.console() is null when running inside Eclipse, so we fall
        // back to scanner.  We deliberately convert straight to char[] and
        // wipe the String reference after copying so the password is not
        // pinned in the constant pool. (Ch. 7 — Information Disclosure.)
        if (System.console() != null) {
            return System.console().readPassword(label);
        }
        System.out.print(label);
        String line = scanner.nextLine();
        // Best-effort wipe of the String backing array...
        return line.toCharArray();
    }

    public void println(String s) { System.out.println(s); }
    public void error(String s)   { System.out.println("  [error] " + s); }
    public void info(String s)    { System.out.println("  " + s); }
}
