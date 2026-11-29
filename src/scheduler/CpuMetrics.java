package scheduler;

import java.util.ArrayList;
import java.util.List;
import model.CpuResult;
import model.GanttBlock;
import model.Process;
import model.ProcessResult;

/**
 * Shared CPU formulas used by BOTH CPU schedulers.
 *
 * A scheduler only has to produce a Gantt chart (a list of blocks like
 * "1" from 0 to 4, "IDLE" from 4 to 6, ...). This class reads the chart
 * and calculates everything else, so both algorithms use the same formulas.
 *
 * The formulas:
 *   completion time = the end of the process's LAST block
 *   first run time  = the start of the process's FIRST block
 *   turnaround      = completion - arrival
 *   waiting         = turnaround - burst
 *   response        = first run - arrival
 *   total time      = end of the last block in the chart
 *   utilization     = busy time / total time * 100
 *   throughput      = number of processes / total time
 */
public class CpuMetrics {

    public static CpuResult build(List<Process> processes, List<GanttBlock> gantt) {
        List<ProcessResult> rows = new ArrayList<>();
        double totalWaiting = 0;
        double totalTurnaround = 0;
        double totalResponse = 0;

        // Step 1: work out the numbers for each process.
        for (Process p : processes) {
            int firstRun = findFirstRun(p, gantt);
            int completion = findCompletion(p, gantt);

            int turnaround = completion - p.getArrival();
            int waiting = turnaround - p.getBurst();
            int response = firstRun - p.getArrival();

            rows.add(new ProcessResult(p.getPid(), p.getArrival(), p.getBurst(), p.getPriority(),
                    completion, turnaround, waiting, response));

            totalWaiting += waiting;
            totalTurnaround += turnaround;
            totalResponse += response;
        }

        // Step 2: work out the summary numbers for the whole run.
        int count = processes.size();
        int totalTime = findTotalTime(gantt);
        int busyTime = findBusyTime(gantt);

        double avgWaiting = 0;
        double avgTurnaround = 0;
        double avgResponse = 0;
        double utilization = 0;
        double throughput = 0;

        // The "if" checks avoid dividing by zero when there is nothing to schedule.
        if (count > 0) {
            avgWaiting = totalWaiting / count;
            avgTurnaround = totalTurnaround / count;
            avgResponse = totalResponse / count;
        }
        if (totalTime > 0) {
            utilization = (double) busyTime / totalTime * 100;
            throughput = (double) count / totalTime;
        }

        return new CpuResult(gantt, rows, avgWaiting, avgTurnaround, avgResponse,
                utilization, throughput, totalTime);
    }

    /** Start time of the first block that belongs to this process. */
    private static int findFirstRun(Process p, List<GanttBlock> gantt) {
        String label = String.valueOf(p.getPid()); // blocks are labelled with the PID as text
        for (GanttBlock block : gantt) {
            if (block.getLabel().equals(label)) {
                return block.getStart(); // chart is in time order, so the first match is the earliest
            }
        }
        // Every process must appear in the chart. If not, the scheduler has a bug.
        throw new IllegalStateException("PID " + p.getPid() + " is missing from the Gantt chart");
    }

    /** End time of the last block that belongs to this process. */
    private static int findCompletion(Process p, List<GanttBlock> gantt) {
        String label = String.valueOf(p.getPid());
        int completion = 0;
        for (GanttBlock block : gantt) {
            if (block.getLabel().equals(label)) {
                completion = block.getEnd(); // keeps getting overwritten, so the last match wins
            }
        }
        return completion;
    }

    /** The chart starts at time 0, so total time is just the end of the last block. */
    private static int findTotalTime(List<GanttBlock> gantt) {
        if (gantt.isEmpty()) {
            return 0;
        }
        return gantt.get(gantt.size() - 1).getEnd();
    }

    /** Add up the length of every block that is not IDLE. */
    private static int findBusyTime(List<GanttBlock> gantt) {
        int busy = 0;
        for (GanttBlock block : gantt) {
            if (!block.isIdle()) {
                busy += block.getEnd() - block.getStart();
            }
        }
        return busy;
    }
}
