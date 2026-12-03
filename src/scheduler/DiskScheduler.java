package scheduler;

import model.Direction;
import model.DiskResult;

public interface DiskScheduler {
    String name();
    boolean usesDirection();
    DiskResult schedule(int[] requests, int initialHead, int diskSize, Direction direction);
}
