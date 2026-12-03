package villanueva;

import java.util.Arrays;
import model.Direction;
import model.DiskResult;
import scheduler.DiskScheduler;

/**
 * First-Come, First-Served disk scheduler.
 * Owner: R Villanueva
 *
 * Requests are served exactly in the order they were given.
 *
 * Example: head = 50, requests = {90, 10}
 *   50 -> 90 moves 40, 90 -> 10 moves 80
 *   total = 120, average = 120 / 2 = 60
 */
public class FcfsDiskScheduler implements DiskScheduler {

    @Override
    public String name() {
        return "FCFS";
    }

    @Override
    public boolean usesDirection() {
        return false; // FCFS ignores direction
    }

    @Override
    public DiskResult schedule(int[] requests, int initialHead, int diskSize, Direction direction) {
        // The service order is just the input order (copied, so the input is never changed).
        int[] sequence = Arrays.copyOf(requests, requests.length);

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
