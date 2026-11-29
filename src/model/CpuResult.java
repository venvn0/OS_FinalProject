package model;

import java.util.List;

/** Everything a CPU scheduler returns: the Gantt chart, one row per process, and summary numbers. */
public class CpuResult {
    private final List<GanttBlock> gantt;
    private final List<ProcessResult> processes;
    private final double avgWaiting;
    private final double avgTurnaround;
    private final double avgResponse;
    private final double utilization; // percent, 0 to 100
    private final double throughput;  // processes per time unit
    private final int totalTime;      // from time 0 to the last completion

    public CpuResult(List<GanttBlock> gantt, List<ProcessResult> processes,
                     double avgWaiting, double avgTurnaround, double avgResponse,
                     double utilization, double throughput, int totalTime) {
        this.gantt = gantt;
        this.processes = processes;
        this.avgWaiting = avgWaiting;
        this.avgTurnaround = avgTurnaround;
        this.avgResponse = avgResponse;
        this.utilization = utilization;
        this.throughput = throughput;
        this.totalTime = totalTime;
    }

    public List<GanttBlock> getGantt()        { return gantt; }
    public List<ProcessResult> getProcesses() { return processes; }
    public double getAvgWaiting()             { return avgWaiting; }
    public double getAvgTurnaround()          { return avgTurnaround; }
    public double getAvgResponse()            { return avgResponse; }
    public double getUtilization()            { return utilization; }
    public double getThroughput()             { return throughput; }
    public int getTotalTime()                 { return totalTime; }
}
