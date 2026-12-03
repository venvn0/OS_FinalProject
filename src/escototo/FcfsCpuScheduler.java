package escototo;

import java.util.ArrayList;
import java.util.List;
import model.CpuResult;
import model.GanttBlock;
import model.Process;
import scheduler.CpuScheduler;

/**
 * First-Come, First-Served CPU scheduler (non-preemptive).
 * Owner: Escototo
 *
 * Processes run in the order they arrive. Once a process starts, it runs
 * until it finishes. Ties on arrival time go to the lower PID.
 *
 * Example: P1 (arrival 0, burst 3), P2 (arrival 5, burst 2)
 *   Gantt chart: P1 [0-3], IDLE [3-5], P2 [5-7]
 */
public class FcfsCpuScheduler implements CpuScheduler {

    @Override
    public String name() {
        return "FCFS (Non-preemptive)";
    }

    @Override
    public boolean usesPriority() {
        return false;
    }

    @Override
    public CpuResult schedule(List<Process> processes) {
        // Step 1: copy the list (never change the caller's list), then sort
        // by arrival time, and by PID when two processes arrive together.
        List<Process> order = new ArrayList<>(processes);
        order.sort((a, b) -> {
            if (a.getArrival() != b.getArrival()) {
                return Integer.compare(a.getArrival(), b.getArrival());
            }
            return Integer.compare(a.getPid(), b.getPid());
        });

        // Step 2: walk through the processes in that order.
        List<GanttBlock> gantt = new ArrayList<>();
        int clock = 0;
        for (Process p : order) {
            // Nothing has arrived yet, so the CPU sits idle until this process arrives.
            if (clock < p.getArrival()) {
                gantt.add(new GanttBlock(GanttBlock.IDLE, clock, p.getArrival()));
                clock = p.getArrival();
            }
            // Run the whole burst in one go (non-preemptive).
            int completion = clock + p.getBurst();
            gantt.add(new GanttBlock(String.valueOf(p.getPid()), clock, completion));
            clock = completion;
        }

        // Step 3: CpuMetrics reads the chart and computes every time and average.
        // The rows come back in the same order the user typed them.
        return CpuMetrics.build(processes, gantt);
    }
}
