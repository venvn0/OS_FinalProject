package vergara;

import java.util.ArrayList;
import java.util.List;
import escototo.CpuMetrics;
import model.CpuResult;
import model.GanttBlock;
import model.Process;
import scheduler.CpuScheduler;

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
        List<Process> list = new ArrayList<>(processes);
        int n = list.size();

        int[] remaining = new int[n];
        int unfinished = 0;
        for (int i = 0; i < n; i++) {
            remaining[i] = list.get(i).getBurst();
            if (remaining[i] > 0) {
                unfinished++;
            }
        }

        List<String> ticks = new ArrayList<>();
        int clock = 0;
        int running = -1;

        while (unfinished > 0) {
            int chosen = pickProcess(list, remaining, clock, running);

            if (chosen == -1) {
                ticks.add(GanttBlock.IDLE);
            } else {
                ticks.add(String.valueOf(list.get(chosen).getPid()));
                remaining[chosen]--;
                if (remaining[chosen] == 0) {
                    unfinished--;
                    chosen = -1;
                }
            }
            running = chosen;
            clock++;
        }

        return CpuMetrics.build(processes, mergeTicks(ticks));
    }

    private int pickProcess(List<Process> list, int[] remaining, int clock, int running) {
        int best = -1;
        for (int i = 0; i < list.size(); i++) {
            boolean ready = list.get(i).getArrival() <= clock && remaining[i] > 0;
            if (ready && (best == -1 || isBetter(list.get(i), list.get(best)))) {
                best = i;
            }
        }

        if (running != -1 && remaining[running] > 0) {
            if (list.get(best).getPriority() < list.get(running).getPriority()) {
                return best;
            }
            return running;
        }
        return best;
    }

    private boolean isBetter(Process a, Process b) {
        if (a.getPriority() != b.getPriority()) {
            return a.getPriority() < b.getPriority();
        }
        if (a.getArrival() != b.getArrival()) {
            return a.getArrival() < b.getArrival();
        }
        return a.getPid() < b.getPid();
    }

    private List<GanttBlock> mergeTicks(List<String> ticks) {
        List<GanttBlock> gantt = new ArrayList<>();
        int start = 0;
        for (int t = 1; t <= ticks.size(); t++) {
            if (t == ticks.size() || !ticks.get(t).equals(ticks.get(start))) {
                gantt.add(new GanttBlock(ticks.get(start), start, t));
                start = t;
            }
        }
        return gantt;
    }
}
