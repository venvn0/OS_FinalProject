package deguzman;

import java.util.Arrays;
import model.Direction;
import model.DiskResult;
import scheduler.DiskScheduler;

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
        int[] sorted = Arrays.copyOf(requests, requests.length);
        Arrays.sort(sorted);

        int[] sequence = new int[sorted.length];
        int next = 0;

        if (direction == Direction.UP) {
            for (int i = 0; i < sorted.length; i++) {
                if (sorted[i] >= initialHead) {
                    sequence[next++] = sorted[i];
                }
            }
            for (int i = sorted.length - 1; i >= 0; i--) {
                if (sorted[i] < initialHead) {
                    sequence[next++] = sorted[i];
                }
            }
        } else {
            for (int i = sorted.length - 1; i >= 0; i--) {
                if (sorted[i] <= initialHead) {
                    sequence[next++] = sorted[i];
                }
            }
            for (int i = 0; i < sorted.length; i++) {
                if (sorted[i] > initialHead) {
                    sequence[next++] = sorted[i];
                }
            }
        }

        int[] movements = new int[sequence.length];
        int current = initialHead;
        int total = 0;
        for (int i = 0; i < sequence.length; i++) {
            movements[i] = Math.abs(current - sequence[i]);
            total += movements[i];
            current = sequence[i];
        }

        double average = sequence.length > 0 ? (double) total / sequence.length : 0;

        return new DiskResult(initialHead, sequence, movements, total, average);
    }
}
