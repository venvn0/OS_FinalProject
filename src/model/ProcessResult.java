package model;

public class ProcessResult {
    private final int pid;
    private final int arrival;
    private final int burst;
    private final int priority;
    private final int completion;
    private final int turnaround;
    private final int waiting;
    private final int response;

    public ProcessResult(int pid, int arrival, int burst, int priority,
                         int completion, int turnaround, int waiting, int response) {
        this.pid = pid;
        this.arrival = arrival;
        this.burst = burst;
        this.priority = priority;
        this.completion = completion;
        this.turnaround = turnaround;
        this.waiting = waiting;
        this.response = response;
    }

    public int getPid()        { return pid; }
    public int getArrival()    { return arrival; }
    public int getBurst()      { return burst; }
    public int getPriority()   { return priority; }
    public int getCompletion() { return completion; }
    public int getTurnaround() { return turnaround; }
    public int getWaiting()    { return waiting; }
    public int getResponse()   { return response; }
}
