package scheduler;

import model.Direction;
import model.DiskResult;

/** Contract every disk algorithm implements. Must not modify the input array. */
public interface DiskScheduler {
    String name();             // e.g. "LOOK"
    boolean usesDirection();   // true only for LookScheduler
    DiskResult schedule(int[] requests, int initialHead, int diskSize, Direction direction);
}
