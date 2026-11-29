import java.util.List;
import model.CpuResult;
import model.GanttBlock;
import model.Process;
import model.ProcessResult;
import scheduler.CpuMetrics;

/**
 * Plain-Java test harness (no JUnit). Run from the project root:
 *   javac -d out $(find src test -name "*.java") && java -cp out TestRunner
 * Scheduler owners add their cases below the CpuMetrics checks.
 */
public class TestRunner {
    private static int passed = 0, failed = 0;

    public static void main(String[] args) {
        testMetricsWithIdle();
        testMetricsPreempted();
        System.out.println("\n" + passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }

    // ---- helpers ----
    static void check(String name, boolean ok) {
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
        if (ok) passed++; else failed++;
    }

    static boolean close(double a, double b) { return Math.abs(a - b) < 1e-9; }

    // ---- CpuMetrics ----
    /** Idle at start: P1 arrives at 2 (burst 3), P2 arrives at 3 (burst 2). */
    static void testMetricsWithIdle() {
        List<Process> ps = List.of(new Process(1, 2, 3), new Process(2, 3, 2));
        List<GanttBlock> g = List.of(
                new GanttBlock("IDLE", 0, 2), new GanttBlock("1", 2, 5), new GanttBlock("2", 5, 7));
        CpuResult r = CpuMetrics.build(ps, g);
        ProcessResult p2 = r.getProcesses().get(1);
        check("metrics/idle: P2 completion 7", p2.getCompletion() == 7);
        check("metrics/idle: P2 turnaround 4", p2.getTurnaround() == 4);
        check("metrics/idle: P2 waiting 2", p2.getWaiting() == 2);
        check("metrics/idle: P2 response 2", p2.getResponse() == 2);
        check("metrics/idle: avg waiting 1.0", close(r.getAvgWaiting(), 1.0));
        check("metrics/idle: utilization 5/7", close(r.getUtilization(), 5.0 / 7 * 100));
        check("metrics/idle: throughput 2/7", close(r.getThroughput(), 2.0 / 7));
    }

    /** Preempted process: P1 (arr 0, burst 4) split around P2 (arr 1, burst 2). */
    static void testMetricsPreempted() {
        List<Process> ps = List.of(new Process(1, 0, 4), new Process(2, 1, 2));
        List<GanttBlock> g = List.of(
                new GanttBlock("1", 0, 1), new GanttBlock("2", 1, 3), new GanttBlock("1", 3, 6));
        CpuResult r = CpuMetrics.build(ps, g);
        ProcessResult p1 = r.getProcesses().get(0);
        check("metrics/preempt: P1 completion 6", p1.getCompletion() == 6);
        check("metrics/preempt: P1 waiting 2", p1.getWaiting() == 2);
        check("metrics/preempt: P1 response 0", p1.getResponse() == 0);
        check("metrics/preempt: utilization 100", close(r.getUtilization(), 100.0));
    }
}
