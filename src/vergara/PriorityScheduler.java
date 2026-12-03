package vergara;

import java.util.ArrayList;
import java.util.List;
import escototo.CpuMetrics;
import model.CpuResult;
import model.GanttBlock;
import model.Process;
import scheduler.CpuScheduler;

/**
 * Preemptive Priority CPU scheduler.
 * Owner: Vergara
 *
 * Lower priority number = higher priority. The simulation moves forward one
 * time unit at a time. At every tick the CPU runs the most important ready
 * process. The running process is only pushed off the CPU (preempted) when a
 * ready process has a STRICTLY lower priority number. Equal priority never
 * preempts. No aging.
 *
 * Tie-break when choosing a new process: lowest priority number, then earlier
 * arrival, then lower PID.
 *
 * Example: P1 (arr 0, burst 4, pri 3), P2 (arr 1, burst 2, pri 1)
 *   t=0: only P1 is ready, P1 runs.
 *   t=1: P2 arrives with priority 1 < 3, so P2 preempts P1.
 *   t=3: P2 is done, P1 continues.
 *   Gantt chart: P1 [0-1], P2 [1-3], P1 [3-6]
 */
public class PriorityScheduler implements CpuScheduler {

    @Override
    public String name() {
        return "Priority (Preemptive)";
    }

    @Override
    public boolean usesPriority() {
        return true;
    }

    @Override
    public CpuResult schedule(List<Process> processes) {
        // Work on a copy so the caller's list is never changed.
        List<Process> list = new ArrayList<>(processes);
        int n = list.size();

        // remaining[i] = how much CPU time process i still needs.
        int[] remaining = new int[n];
        int unfinished = 0;
        for (int i = 0; i < n; i++) {
            remaining[i] = list.get(i).getBurst();
            if (remaining[i] > 0) {
                unfinished++;
            }
        }

        // One label per time unit: "1", "1", "2", "IDLE", ...
        // They are merged into Gantt blocks at the end.
        List<String> ticks = new ArrayList<>();
        int clock = 0;
        int running = -1; // index of the process on the CPU, -1 = none

        while (unfinished > 0) {
            int chosen = pickProcess(list, remaining, clock, running);

            if (chosen == -1) {
                ticks.add(GanttBlock.IDLE); // nothing has arrived yet
            } else {
                ticks.add(String.valueOf(list.get(chosen).getPid()));
                remaining[chosen]--;
                if (remaining[chosen] == 0) {
                    unfinished--;
                    chosen = -1; // finished, so nothing is "running" next tick
                }
            }
            running = chosen;
            clock++;
        }

        // CpuMetrics reads the chart and computes every time and average.
        return CpuMetrics.build(processes, mergeTicks(ticks));
    }

    /**
     * Decides which process gets the CPU for the tick starting at {@code clock}.
     * Returns its index, or -1 if no process is ready (the CPU is idle).
     */
    private int pickProcess(List<Process> list, int[] remaining, int clock, int running) {
        // Find the best ready process using the tie-break rules.
        int best = -1;
        for (int i = 0; i < list.size(); i++) {
            boolean ready = list.get(i).getArrival() <= clock && remaining[i] > 0;
            if (ready && (best == -1 || isBetter(list.get(i), list.get(best)))) {
                best = i;
            }
        }

        // Keep the running process unless the best one has a STRICTLY
        // smaller priority number. (Equal priority never preempts.)
        if (running != -1 && remaining[running] > 0) {
            if (list.get(best).getPriority() < list.get(running).getPriority()) {
                return best;     // preempt
            }
            return running;      // keep going
        }
        return best;
    }

    /** True if a should be chosen over b: lower priority number, then earlier arrival, then lower PID. */
    private boolean isBetter(Process a, Process b) {
        if (a.getPriority() != b.getPriority()) {
            return a.getPriority() < b.getPriority();
        }
        if (a.getArrival() != b.getArrival()) {
            return a.getArrival() < b.getArrival();
        }
        return a.getPid() < b.getPid();
    }

    /** Joins consecutive ticks with the same label: 1,1,2,2,2 becomes 1[0-2], 2[2-5]. */
    private List<GanttBlock> mergeTicks(List<String> ticks) {
        List<GanttBlock> gantt = new ArrayList<>();
        int start = 0;
        for (int t = 1; t <= ticks.size(); t++) {
            // Close the current block at the end of the list or when the label changes.
            if (t == ticks.size() || !ticks.get(t).equals(ticks.get(start))) {
                gantt.add(new GanttBlock(ticks.get(start), start, t));
                start = t;
            }
        }
        return gantt;
    }
}
