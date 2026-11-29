package model;

/**
 * One process given to a CPU scheduler. Immutable, so schedulers cannot
 * accidentally change the input.
 * Note: this class intentionally shares its name with java.lang.Process;
 * inside this project the explicit import of model.Process wins.
 */
public final class Process {
    private final int pid;
    private final int arrival;
    private final int burst;
    private final int priority; // lower number = higher priority; ignored by FCFS

    public Process(int pid, int arrival, int burst, int priority) {
        this.pid = pid;
        this.arrival = arrival;
        this.burst = burst;
        this.priority = priority;
    }

    /** Convenience constructor for algorithms without priority. */
    public Process(int pid, int arrival, int burst) {
        this(pid, arrival, burst, 0);
    }

    public int getPid()      { return pid; }
    public int getArrival()  { return arrival; }
    public int getBurst()    { return burst; }
    public int getPriority() { return priority; }
}
