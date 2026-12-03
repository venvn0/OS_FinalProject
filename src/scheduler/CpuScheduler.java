package scheduler;

import java.util.List;
import model.CpuResult;
import model.Process;

public interface CpuScheduler {
    String name();
    boolean usesPriority();
    CpuResult schedule(List<Process> processes);
}
