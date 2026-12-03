import java.util.Arrays;
import java.util.List;
import model.CpuResult;
import model.Direction;
import model.DiskResult;
import model.GanttBlock;
import model.Process;
import model.ProcessResult;
import scheduler.CpuMetrics;
import scheduler.disk.LookScheduler;

public class TestRunner {
    private static int passed = 0, failed = 0;

    public static void main(String[] args) {
        testMetricsWithIdle();
        testMetricsPreempted();
        testLook();
        System.out.println("\n" + passed + " passed, " + failed + " failed");
        if (failed > 0)
            System.exit(1);
    }

    static void check(String name, boolean ok) {
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
        if (ok)
            passed++;
        else
            failed++;
    }

    static boolean close(double a, double b) {
        return Math.abs(a - b) < 1e-9;
    }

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

    // ---- LOOK (R Villanueva) ----
    static void testLook() {
        // Textbook queue, head 53.
        int[] book = {98, 183, 37, 122, 14, 124, 65, 67};
        checkLook("look/textbook UP", book, 53, Direction.UP,
                new int[] {65, 67, 98, 122, 124, 183, 37, 14}, 299);
        checkLook("look/textbook DOWN", book, 53, Direction.DOWN,
                new int[] {37, 14, 65, 67, 98, 122, 124, 183}, 208);
        // Head at the disk edges.
        checkLook("look/head at 0", new int[] {50, 20, 0}, 0, Direction.DOWN,
                new int[] {0, 20, 50}, 50);
        checkLook("look/head at N-1", new int[] {199, 100, 150}, 199, Direction.UP,
                new int[] {199, 150, 100}, 99);
        // Duplicates are served back to back with 0 movement.
        checkLook("look/duplicates", new int[] {70, 30, 70}, 50, Direction.UP,
                new int[] {70, 70, 30}, 60);
        // Request equal to the head is served first with 0 movement.
        checkLook("look/request equals head", new int[] {80, 50, 20}, 50, Direction.DOWN,
                new int[] {50, 20, 80}, 90);
        // No requests in the starting direction: turn around immediately.
        checkLook("look/none above, UP", new int[] {40, 10, 70}, 100, Direction.UP,
                new int[] {70, 40, 10}, 90);
        checkLook("look/none below, DOWN", new int[] {150, 120, 180}, 100, Direction.DOWN,
                new int[] {120, 150, 180}, 80);
        // 20 requests: 0, 10, ..., 190 in scrambled order. Head 95 going UP
        // serves 100..190, then 90..0. Total = (190 - 95) + (190 - 0) = 285.
        int[] twenty = {130, 0, 70, 190, 40, 110, 10, 160, 90, 20,
                        180, 50, 100, 30, 150, 60, 170, 80, 120, 140};
        checkLook("look/20 requests", twenty, 95, Direction.UP,
                new int[] {100, 110, 120, 130, 140, 150, 160, 170, 180, 190,
                           90, 80, 70, 60, 50, 40, 30, 20, 10, 0}, 285);
    }

    /** Runs LOOK on disk size 200 and checks sequence, every movement, total and average. */
    static void checkLook(String name, int[] requests, int head, Direction dir,
                          int[] expectedSeq, int expectedTotal) {
        int[] before = requests.clone();
        DiskResult r = new LookScheduler().schedule(requests, head, 200, dir);

        // Expected movements worked out from the expected sequence.
        int[] expectedMoves = new int[expectedSeq.length];
        int pos = head;
        for (int i = 0; i < expectedSeq.length; i++) {
            expectedMoves[i] = Math.abs(pos - expectedSeq[i]);
            pos = expectedSeq[i];
        }

        boolean ok = Arrays.equals(r.getSequence(), expectedSeq)
                && Arrays.equals(r.getMovements(), expectedMoves)
                && r.getTotalMovement() == expectedTotal
                && close(r.getAverageSeek(), (double) expectedTotal / expectedSeq.length)
                && Arrays.equals(requests, before); // input must not be modified
        check(name + " (total " + expectedTotal + ")", ok);
        if (!ok) {
            System.out.println("      got " + Arrays.toString(r.getSequence())
                    + " total " + r.getTotalMovement());
        }
    }
}
