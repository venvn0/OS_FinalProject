package model;

public class Process {
    private final int pid;
    private final int arrival;
    private final int burst;
    private final int priority;

    public Process(int pid, int arrival, int burst, int priority) {
        this.pid = pid;
        this.arrival = arrival;
        this.burst = burst;
        this.priority = priority;
    }

    public Process(int pid, int arrival, int burst) {
        this(pid, arrival, burst, 0);
    }

    public int getPid()      { return pid; }
    public int getArrival()  { return arrival; }
    public int getBurst()    { return burst; }
    public int getPriority() { return priority; }
}
