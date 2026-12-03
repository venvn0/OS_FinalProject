package escototo;

import java.util.ArrayList;
import java.util.List;
import model.CpuResult;
import model.GanttBlock;
import model.Process;
import model.ProcessResult;

public class CpuMetrics {

    public static CpuResult build(List<Process> processes, List<GanttBlock> gantt) {
        List<ProcessResult> rows = new ArrayList<>();
        double totalWaiting = 0;
        double totalTurnaround = 0;
        double totalResponse = 0;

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

        int count = processes.size();
        int totalTime = findTotalTime(gantt);
        int busyTime = findBusyTime(gantt);

        double avgWaiting = 0;
        double avgTurnaround = 0;
        double avgResponse = 0;
        double utilization = 0;
        double throughput = 0;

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

    private static int findFirstRun(Process p, List<GanttBlock> gantt) {
        String label = String.valueOf(p.getPid());
        for (GanttBlock block : gantt) {
            if (block.getLabel().equals(label)) {
                return block.getStart();
            }
        }
        throw new IllegalStateException("PID " + p.getPid() + " is missing from the Gantt chart");
    }

    private static int findCompletion(Process p, List<GanttBlock> gantt) {
        String label = String.valueOf(p.getPid());
        int completion = 0;
        for (GanttBlock block : gantt) {
            if (block.getLabel().equals(label)) {
                completion = block.getEnd();
            }
        }
        return completion;
    }

    private static int findTotalTime(List<GanttBlock> gantt) {
        if (gantt.isEmpty()) {
            return 0;
        }
        return gantt.get(gantt.size() - 1).getEnd();
    }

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
