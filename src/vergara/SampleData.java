package vergara;

import model.Direction;

public class SampleData {

    public static final String[][] FCFS_CPU = {
        {"1", "0", "5"},
        {"2", "1", "3"},
        {"3", "2", "8"},
        {"4", "3", "6"},
        {"5", "20", "2"},
    };

    public static final String[][] PRIORITY_CPU = {
        {"1", "0", "8", "3"},
        {"2", "1", "4", "1"},
        {"3", "2", "2", "4"},
        {"4", "3", "1", "2"},
        {"5", "4", "3", "3"},
    };

    public static final String DISK_REQUESTS = "98, 183, 37, 122, 14, 124, 65, 67";
    public static final String DISK_HEAD = "53";
    public static final String DISK_SIZE = "200";
    public static final Direction DISK_DIRECTION = Direction.UP;

    public static String[][] cpuRows(boolean usesPriority) {
        return usesPriority ? PRIORITY_CPU : FCFS_CPU;
    }
}
