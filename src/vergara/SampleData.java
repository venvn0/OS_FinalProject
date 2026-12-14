package vergara;

import java.util.Random;
import java.util.StringJoiner;
import model.Direction;

public class SampleData {

    private static final Random RANDOM = new Random();

    private static final int MIN_SAMPLE_PROCESSES = 4;
    private static final int MAX_SAMPLE_PROCESSES = 6;
    private static final int MAX_ARRIVAL = 10;
    private static final int MAX_BURST = 10;
    private static final int MAX_PRIORITY = 5;

    private static final int SAMPLE_DISK_SIZE = 200;
    private static final int MIN_SAMPLE_REQUESTS = 6;
    private static final int MAX_SAMPLE_REQUESTS = 10;

    public static class DiskSample {
        public final String requests;
        public final String head;
        public final String size;
        public final Direction direction;

        DiskSample(String requests, String head, String size, Direction direction) {
            this.requests = requests;
            this.head = head;
            this.size = size;
            this.direction = direction;
        }
    }

    /** Random CPU rows: PID, arrival, burst (and priority when usesPriority). */
    public static String[][] cpuRows(boolean usesPriority) {
        int n = between(MIN_SAMPLE_PROCESSES, MAX_SAMPLE_PROCESSES);
        String[][] rows = new String[n][usesPriority ? 4 : 3];
        for (int i = 0; i < n; i++) {
            rows[i][0] = String.valueOf(i + 1);
            // First process arrives at 0 so the CPU does not start idle.
            rows[i][1] = String.valueOf(i == 0 ? 0 : between(0, MAX_ARRIVAL));
            rows[i][2] = String.valueOf(between(1, MAX_BURST));
            if (usesPriority) {
                rows[i][3] = String.valueOf(between(1, MAX_PRIORITY));
            }
        }
        return rows;
    }

    /** Random disk request queue, head position and direction on a 200-cylinder disk. */
    public static DiskSample disk() {
        int count = between(MIN_SAMPLE_REQUESTS, MAX_SAMPLE_REQUESTS);
        StringJoiner requests = new StringJoiner(", ");
        for (int i = 0; i < count; i++) {
            requests.add(String.valueOf(RANDOM.nextInt(SAMPLE_DISK_SIZE)));
        }
        String head = String.valueOf(RANDOM.nextInt(SAMPLE_DISK_SIZE));
        Direction direction = RANDOM.nextBoolean() ? Direction.UP : Direction.DOWN;
        return new DiskSample(requests.toString(), head, String.valueOf(SAMPLE_DISK_SIZE), direction);
    }

    private static int between(int min, int max) {
        return min + RANDOM.nextInt(max - min + 1);
    }
}
