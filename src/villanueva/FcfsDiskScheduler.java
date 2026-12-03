package villanueva;

import java.util.Arrays;
import model.Direction;
import model.DiskResult;
import scheduler.DiskScheduler;

public class FcfsDiskScheduler implements DiskScheduler {

    @Override
    public String name() {
        return "FCFS";
    }

    @Override
    public boolean usesDirection() {
        return false;
    }

    @Override
    public DiskResult schedule(int[] requests, int initialHead, int diskSize, Direction direction) {
        int[] sequence = Arrays.copyOf(requests, requests.length);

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
