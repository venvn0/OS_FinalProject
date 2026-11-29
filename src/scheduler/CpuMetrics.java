package scheduler;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import model.CpuResult;
import model.GanttBlock;
import model.Process;
import model.ProcessResult;

/**
 * Shared CPU formulas. BOTH CPU schedulers hand their Gantt chart to build(),
 * so every metric is computed identically no matter which algorithm ran.
 *
 * Everything is derived from the Gantt chart:
 *   first run   = start of the process's first block
 *   completion  = end of the process's last block
 *   turnaround  = completion - arrival
 *   waiting     = turnaround - burst
 *   response    = first run - arrival
 *   total time  = 0 to the last completion (end of the last block)
 *   utilization = busy time / total time * 100
 *   throughput  = number of processes / total time
 */
public final class CpuMetrics {

    private CpuMetrics() { } // static helper only

    public static CpuResult build(List<Process> processes, List<GanttBlock> gantt) {
        List<ProcessResult> rows = new ArrayList<>();
        long sumWaiting = 0, sumTurnaround = 0, sumResponse = 0;

        for (Process p : processes) {
            String label = String.valueOf(p.getPid());
            int firstRun = -1;
            int completion = -1;
            for (GanttBlock b : gantt) {
                if (b.getLabel().equals(label)) {
                    if (firstRun < 0) firstRun = b.getStart(); // first block seen = first run
                    completion = b.getEnd();                   // last block seen = completion
                }
            }
            // A process missing from the chart means the scheduler is buggy; fail loudly.
            if (firstRun < 0) {
                throw new IllegalStateException("PID " + p.getPid() + " never ran in the Gantt chart");
            }
            int turnaround = completion - p.getArrival();
            int waiting = turnaround - p.getBurst();
            int response = firstRun - p.getArrival();
            rows.add(new ProcessResult(p.getPid(), p.getArrival(), p.getBurst(), p.getPriority(),
                    completion, turnaround, waiting, response));
            sumWaiting += waiting;
            sumTurnaround += turnaround;
            sumResponse += response;
        }
        rows.sort(Comparator.comparingInt(ProcessResult::getPid));

        int totalTime = gantt.isEmpty() ? 0 : gantt.get(gantt.size() - 1).getEnd();
        int busy = 0;
        for (GanttBlock b : gantt) {
            if (!b.isIdle()) busy += b.getEnd() - b.getStart();
        }

        int n = processes.size();
        double avgW = n == 0 ? 0 : (double) sumWaiting / n;
        double avgT = n == 0 ? 0 : (double) sumTurnaround / n;
        double avgR = n == 0 ? 0 : (double) sumResponse / n;
        double util = totalTime == 0 ? 0 : (double) busy / totalTime * 100;
        double thru = totalTime == 0 ? 0 : (double) n / totalTime;

        return new CpuResult(new ArrayList<>(gantt), rows, avgW, avgT, avgR, util, thru, totalTime);
    }
}
