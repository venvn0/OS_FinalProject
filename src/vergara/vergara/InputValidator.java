package vergara;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import model.Process;

/**
 * Checks and converts what the user typed. Nothing here touches Swing, so it
 * can be tested from TestRunner. When something is wrong it throws an
 * {@link InvalidInputException}; the screens show its message in a JOptionPane.
 * Owner: Vergara
 *
 * Every message the user can see (for the user manual):
 *   CPU screen
 *   - "Enter at least 1 process."
 *   - "At most 50 processes are allowed."
 *   - "Row R: <field> is empty."
 *   - "Row R: <field> must be a whole number (you typed "X")."
 *   - "Row R: <field> cannot be negative."
 *   - "Row R: <field> is too large (maximum 1000)."
 *   - "Row R: Burst Time must be at least 1."
 *   - "PID P is used more than once. Every PID must be different."
 *   Disk screen
 *   - "Disk Size (N) is empty." / "... must be a whole number ..." / "... cannot be negative."
 *   - "Disk Size (N) must be greater than 0."
 *   - "Disk Size (N) is too large (maximum 10000)."
 *   - "Initial Head Position is empty." / "... must be a whole number ..." / "... cannot be negative."
 *   - "Initial Head Position must be between 0 and N-1."
 *   - "Request queue is empty. Enter cylinder numbers separated by commas."
 *   - "Request number K is empty. Check for extra commas."
 *   - "Request number K must be a whole number (you typed "X")."
 *   - "Request number K cannot be negative."
 *   - "Request number K (X) is outside the disk. Cylinders go from 0 to N-1."
 *   - "At most 100 requests are allowed."
 */
public class InputValidator {

    public static final int MIN_PROCESSES = 1;
    public static final int MAX_PROCESSES = 50;
    public static final int MAX_TIME = 1000;       // largest arrival, burst or priority value
    public static final int MAX_DISK_SIZE = 10000;
    public static final int MAX_REQUESTS = 100;

    /** Thrown when the input is not valid. The message is shown to the user as-is. */
    public static class InvalidInputException extends Exception {
        public InvalidInputException(String message) {
            super(message);
        }
    }

    // ------------------------------------------------------------------ CPU

    /**
     * Turns the table contents into processes.
     * Each row is {PID, Arrival, Burst} or {PID, Arrival, Burst, Priority}.
     */
    public static List<Process> parseProcesses(String[][] rows, boolean usesPriority)
            throws InvalidInputException {
        if (rows.length < MIN_PROCESSES) {
            throw new InvalidInputException("Enter at least " + MIN_PROCESSES + " process.");
        }
        if (rows.length > MAX_PROCESSES) {
            throw new InvalidInputException("At most " + MAX_PROCESSES + " processes are allowed.");
        }

        List<Process> processes = new ArrayList<>();
        Set<Integer> seenPids = new HashSet<>();

        for (int r = 0; r < rows.length; r++) {
            String row = "Row " + (r + 1) + ": ";
            int pid = parseNumber(rows[r][0], row + "PID", MAX_TIME);
            int arrival = parseNumber(rows[r][1], row + "Arrival Time", MAX_TIME);
            int burst = parseNumber(rows[r][2], row + "Burst Time", MAX_TIME);
            int priority = 0;
            if (usesPriority) {
                priority = parseNumber(rows[r][3], row + "Priority", MAX_TIME);
            }

            if (burst == 0) {
                throw new InvalidInputException(row + "Burst Time must be at least 1.");
            }
            // Set.add returns false if the PID was already in the set.
            if (!seenPids.add(pid)) {
                throw new InvalidInputException(
                        "PID " + pid + " is used more than once. Every PID must be different.");
            }
            processes.add(new Process(pid, arrival, burst, priority));
        }
        return processes;
    }

    // ----------------------------------------------------------------- Disk

    /** Reads the disk size N. Must be from 1 to MAX_DISK_SIZE. */
    public static int parseDiskSize(String text) throws InvalidInputException {
        int n = parseNumber(text, "Disk Size (N)", MAX_DISK_SIZE);
        if (n <= 0) {
            throw new InvalidInputException("Disk Size (N) must be greater than 0.");
        }
        return n;
    }

    /** Reads the initial head position. Must be from 0 to N-1. */
    public static int parseHead(String text, int diskSize) throws InvalidInputException {
        int head = parseNumber(text, "Initial Head Position", Integer.MAX_VALUE);
        if (head > diskSize - 1) {
            throw new InvalidInputException("Initial Head Position must be between 0 and "
                    + (diskSize - 1) + ".");
        }
        return head;
    }

    /** Reads a comma-separated request queue such as "98, 183, 37". Each must be from 0 to N-1. */
    public static int[] parseRequests(String text, int diskSize) throws InvalidInputException {
        if (text == null || text.trim().isEmpty()) {
            throw new InvalidInputException(
                    "Request queue is empty. Enter cylinder numbers separated by commas.");
        }
        String[] parts = text.split(",");
        if (parts.length > MAX_REQUESTS) {
            throw new InvalidInputException("At most " + MAX_REQUESTS + " requests are allowed.");
        }

        int[] requests = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            String name = "Request number " + (i + 1);
            if (parts[i].trim().isEmpty()) {
                throw new InvalidInputException(name + " is empty. Check for extra commas.");
            }
            requests[i] = parseNumber(parts[i], name, Integer.MAX_VALUE);
            if (requests[i] > diskSize - 1) {
                throw new InvalidInputException(name + " (" + requests[i]
                        + ") is outside the disk. Cylinders go from 0 to " + (diskSize - 1) + ".");
            }
        }
        return requests;
    }

    // --------------------------------------------------------------- Shared

    /**
     * Reads one whole number that must be from 0 to max.
     * {@code field} names the box in the error message, e.g. "Row 2: Burst Time".
     */
    private static int parseNumber(String text, String field, int max) throws InvalidInputException {
        String t = (text == null) ? "" : text.trim();
        if (t.isEmpty()) {
            throw new InvalidInputException(field + " is empty.");
        }
        // Only digits, with an optional minus sign in front. Rejects "1.5", "abc", "3x".
        if (!t.matches("-?\\d+")) {
            throw new InvalidInputException(
                    field + " must be a whole number (you typed \"" + t + "\").");
        }
        if (t.startsWith("-")) {
            throw new InvalidInputException(field + " cannot be negative.");
        }
        // Too many digits to fit in an int also counts as too large.
        int value;
        try {
            value = Integer.parseInt(t);
        } catch (NumberFormatException e) {
            value = Integer.MAX_VALUE;
        }
        if (value > max) {
            throw new InvalidInputException(field + " is too large (maximum " + max + ").");
        }
        return value;
    }
}
