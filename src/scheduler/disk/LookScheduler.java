package scheduler.disk;

import java.util.Arrays;
import model.Direction;
import model.DiskResult;
import scheduler.DiskScheduler;

/**
 * LOOK disk scheduler.
 * Owner: R Villanueva
 *
 * The head sweeps in one direction, serving every request it passes, and
 * turns around at the LAST PENDING REQUEST (not at the end of the disk).
 * Then it sweeps back the other way to serve whatever is left.
 *
 * Example: head = 50, direction UP, requests = {90, 10, 60, 30}
 *   Going up   (>= 50, ascending):  60, 90
 *   Coming back (< 50, descending): 30, 10
 *   sequence  = 60, 90, 30, 10
 *   movements = 10, 30, 60, 20   -> total 120, average 30
 *   (Note the head turns at 90, it never travels to 199.)
 */
public class LookScheduler implements DiskScheduler {

    @Override
    public String name() {
        return "LOOK";
    }

    @Override
    public boolean usesDirection() {
        return true;
    }

    @Override
    public DiskResult schedule(int[] requests, int initialHead, int diskSize, Direction direction) {
        // Copy then sort, so the caller's array is never modified.
        int[] sorted = Arrays.copyOf(requests, requests.length);
        Arrays.sort(sorted); // ascending: smallest cylinder first

        int[] sequence = new int[sorted.length];
        int next = 0; // next free slot in sequence

        if (direction == Direction.UP) {
            // First sweep (up): requests >= head, smallest first.
            // A request equal to the head is served first, with 0 movement.
            for (int i = 0; i < sorted.length; i++) {
                if (sorted[i] >= initialHead) {
                    sequence[next++] = sorted[i];
                }
            }
            // Second sweep (down): requests < head, largest first.
            for (int i = sorted.length - 1; i >= 0; i--) {
                if (sorted[i] < initialHead) {
                    sequence[next++] = sorted[i];
                }
            }
        } else {
            // First sweep (down): requests <= head, largest first.
            for (int i = sorted.length - 1; i >= 0; i--) {
                if (sorted[i] <= initialHead) {
                    sequence[next++] = sorted[i];
                }
            }
            // Second sweep (up): requests > head, smallest first.
            for (int i = 0; i < sorted.length; i++) {
                if (sorted[i] > initialHead) {
                    sequence[next++] = sorted[i];
                }
            }
        }
        // If there are no requests in the starting direction, the first loop
        // adds nothing and the head simply goes the other way straight away.
        // Duplicates sit next to each other after sorting, so they are served
        // back to back with 0 movement.

        // Head movement: distance from where the head is to the next request.
        int[] movements = new int[sequence.length];
        int current = initialHead;
        int total = 0;
        for (int i = 0; i < sequence.length; i++) {
            movements[i] = Math.abs(current - sequence[i]);
            total += movements[i];
            current = sequence[i];
        }

        // Avoid dividing by zero if the queue is empty.
        double average = sequence.length > 0 ? (double) total / sequence.length : 0;

        return new DiskResult(initialHead, sequence, movements, total, average);
    }
}
