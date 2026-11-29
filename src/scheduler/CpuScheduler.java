package scheduler;

import java.util.List;
import model.CpuResult;
import model.Process;

/** Contract every CPU algorithm implements. Must not modify the input list. */
public interface CpuScheduler {
    String name();            // e.g. "FCFS (Non-preemptive)"
    boolean usesPriority();   // true only for PriorityScheduler
    CpuResult schedule(List<Process> processes);
}
