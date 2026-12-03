package escototo;

import java.util.ArrayList;
import java.util.List;
import model.CpuResult;
import model.GanttBlock;
import model.Process;
import scheduler.CpuScheduler;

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
        List<Process> order = new ArrayList<>(processes);
        order.sort((a, b) -> {
            if (a.getArrival() != b.getArrival()) {
                return Integer.compare(a.getArrival(), b.getArrival());
            }
            return Integer.compare(a.getPid(), b.getPid());
        });

        List<GanttBlock> gantt = new ArrayList<>();
        int clock = 0;
        for (Process p : order) {
            if (clock < p.getArrival()) {
                gantt.add(new GanttBlock(GanttBlock.IDLE, clock, p.getArrival()));
                clock = p.getArrival();
            }
            int completion = clock + p.getBurst();
            gantt.add(new GanttBlock(String.valueOf(p.getPid()), clock, completion));
            clock = completion;
        }

        return CpuMetrics.build(processes, gantt);
    }
}
