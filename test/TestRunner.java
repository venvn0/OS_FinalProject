import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import deguzman.LookScheduler;
import escototo.CpuMetrics;
import escototo.FcfsCpuScheduler;
import model.CpuResult;
import model.Direction;
import model.DiskResult;
import model.GanttBlock;
import model.Process;
import model.ProcessResult;
import scheduler.CpuScheduler;
import scheduler.DiskScheduler;
import vergara.InputValidator;
import vergara.PriorityScheduler;
import villanueva.FcfsDiskScheduler;

/**
 * Plain-Java test harness (no JUnit). Run it and every line says PASS or FAIL.
 * A scheduler case passes only if the sequence AND the computed values match.
 * Owner: Vergara (Testing Lead); each member adds the cases for their own algorithm.
 *
 * TODO: add the facilitator's practice problems and answer keys (Week 8).
 */
public class TestRunner {
    private static int passed = 0, failed = 0;

    public static void main(String[] args) {
        testMetricsWithIdle();
        testMetricsPreempted();
        testFcfsCpu();
        testPriority();
        testFcfsDisk();
        testLook();
        testValidator();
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

    // ================================================================ CpuMetrics (Escototo)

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

    // ================================================================ CPU helpers

    /** Gantt chart as text, e.g. "IDLE[0-2] 1[2-5]". */
    static String ganttString(CpuResult r) {
        StringBuilder sb = new StringBuilder();
        for (GanttBlock b : r.getGantt()) {
            if (sb.length() > 0)
                sb.append(' ');
            sb.append(b);
        }
        return sb.toString();
    }

    /**
     * Runs a CPU scheduler and checks the Gantt chart and every completion time
     * (completions are listed in the same order as the input). Turnaround,
     * waiting and response all come from these through CpuMetrics.
     */
    static CpuResult checkCpu(String name, CpuScheduler s, List<Process> ps,
                              String expectedGantt, int[] expectedCompletion) {
        CpuResult r = s.schedule(ps);
        int[] completion = new int[r.getProcesses().size()];
        for (int i = 0; i < completion.length; i++)
            completion[i] = r.getProcesses().get(i).getCompletion();

        boolean ok = ganttString(r).equals(expectedGantt)
                && Arrays.equals(completion, expectedCompletion);
        check(name, ok);
        if (!ok) {
            System.out.println("      got " + ganttString(r) + "  completions " + Arrays.toString(completion));
        }
        return r;
    }

    // ================================================================ CPU FCFS (Escototo)

    static void testFcfsCpu() {
        CpuScheduler fcfs = new FcfsCpuScheduler();

        CpuResult r = checkCpu("fcfs-cpu/textbook", fcfs,
                List.of(new Process(1, 0, 24), new Process(2, 0, 3), new Process(3, 0, 3)),
                "1[0-24] 2[24-27] 3[27-30]", new int[] {24, 27, 30});
        check("fcfs-cpu/textbook: avg waiting 17", close(r.getAvgWaiting(), 17.0));
        check("fcfs-cpu/textbook: avg turnaround 27", close(r.getAvgTurnaround(), 27.0));
        checkResponseEqualsWaiting("fcfs-cpu/textbook", r);

        r = checkCpu("fcfs-cpu/idle at start", fcfs,
                List.of(new Process(1, 3, 2)),
                "IDLE[0-3] 1[3-5]", new int[] {5});
        check("fcfs-cpu/idle at start: response 0", r.getProcesses().get(0).getResponse() == 0);

        r = checkCpu("fcfs-cpu/idle gap in middle", fcfs,
                List.of(new Process(1, 0, 2), new Process(2, 5, 3)),
                "1[0-2] IDLE[2-5] 2[5-8]", new int[] {2, 8});
        check("fcfs-cpu/idle gap: utilization 62.5", close(r.getUtilization(), 62.5));
        check("fcfs-cpu/idle gap: throughput 2/8", close(r.getThroughput(), 0.25));

        // Same arrival: lower PID goes first, whatever order they were typed in.
        r = checkCpu("fcfs-cpu/simultaneous arrivals", fcfs,
                List.of(new Process(3, 0, 1), new Process(1, 0, 2), new Process(2, 0, 1)),
                "1[0-2] 2[2-3] 3[3-4]", new int[] {4, 2, 3});
        checkResponseEqualsWaiting("fcfs-cpu/simultaneous", r);

        checkCpu("fcfs-cpu/single process", fcfs,
                List.of(new Process(1, 0, 5)), "1[0-5]", new int[] {5});

        // 12 processes, all arriving at 0 with burst 1, typed in reverse PID order.
        List<Process> twelve = new ArrayList<>();
        StringBuilder expected = new StringBuilder();
        int[] completions = new int[12];
        for (int pid = 12; pid >= 1; pid--) {
            twelve.add(new Process(pid, 0, 1));
            completions[12 - pid] = pid;             // P_k finishes at time k
        }
        for (int pid = 1; pid <= 12; pid++) {
            expected.append(pid == 1 ? "" : " ").append(pid).append('[').append(pid - 1).append('-').append(pid).append(']');
        }
        r = checkCpu("fcfs-cpu/12 processes", fcfs, twelve, expected.toString(), completions);
        checkResponseEqualsWaiting("fcfs-cpu/12 processes", r);
    }

    /** In non-preemptive FCFS every process waits only before its first run, so response = waiting. */
    static void checkResponseEqualsWaiting(String name, CpuResult r) {
        boolean ok = true;
        for (ProcessResult p : r.getProcesses())
            ok &= p.getResponse() == p.getWaiting();
        check(name + ": response = waiting", ok);
    }

    // ================================================================ Priority (Vergara)

    static void testPriority() {
        CpuScheduler pri = new PriorityScheduler();

        // P1 is preempted twice: by P2 at t=1 and by P3 at t=3.
        CpuResult r = checkCpu("priority/preempted twice", pri,
                List.of(new Process(1, 0, 6, 3), new Process(2, 1, 1, 1), new Process(3, 3, 1, 2)),
                "1[0-1] 2[1-2] 1[2-3] 3[3-4] 1[4-8]", new int[] {8, 2, 4});
        ProcessResult p1 = r.getProcesses().get(0);
        check("priority/preempted twice: P1 waiting 2, response 0",
                p1.getWaiting() == 2 && p1.getResponse() == 0);

        // Equal priority never preempts.
        checkCpu("priority/equal priority, no preemption", pri,
                List.of(new Process(1, 0, 4, 2), new Process(2, 1, 2, 2)),
                "1[0-4] 2[4-6]", new int[] {4, 6});

        // Same priority and arrival: lower PID first.
        checkCpu("priority/simultaneous arrivals", pri,
                List.of(new Process(2, 0, 2, 1), new Process(1, 0, 2, 1)),
                "1[0-2] 2[2-4]", new int[] {4, 2});

        // Same priority, different arrival: earlier arrival first (P3 before P2).
        checkCpu("priority/tie broken by arrival", pri,
                List.of(new Process(1, 0, 3, 1), new Process(3, 1, 1, 2), new Process(2, 2, 1, 2)),
                "1[0-3] 3[3-4] 2[4-5]", new int[] {3, 4, 5});

        r = checkCpu("priority/idle at start and in middle", pri,
                List.of(new Process(1, 2, 2, 1), new Process(2, 6, 1, 1)),
                "IDLE[0-2] 1[2-4] IDLE[4-6] 2[6-7]", new int[] {4, 7});
        check("priority/idle: utilization 3/7", close(r.getUtilization(), 3.0 / 7 * 100));

        checkCpu("priority/single process", pri,
                List.of(new Process(1, 0, 3, 5)), "1[0-3]", new int[] {3});

        // 10 processes: P_i arrives at i-1 with burst 2 and priority 11-i, so every
        // new arrival preempts. P10 runs 9-11, then P9..P1 finish their last unit in turn.
        List<Process> ten = new ArrayList<>();
        StringBuilder expected = new StringBuilder();
        int[] completions = new int[10];
        for (int i = 1; i <= 10; i++) {
            ten.add(new Process(i, i - 1, 2, 11 - i));
            completions[i - 1] = (i == 10) ? 11 : 21 - i;
        }
        for (int i = 1; i <= 9; i++)
            expected.append(i).append('[').append(i - 1).append('-').append(i).append("] ");
        expected.append("10[9-11]");
        for (int i = 9; i >= 1; i--)
            expected.append(' ').append(i).append('[').append(20 - i).append('-').append(21 - i).append(']');
        checkCpu("priority/10 processes, cascading preemption", pri, ten, expected.toString(), completions);
    }

    // ================================================================ Disk helper

    /** Runs a disk scheduler on disk size 200 and checks sequence, every movement, total and average. */
    static void checkDisk(String name, DiskScheduler s, int[] requests, int head, Direction dir,
                          int[] expectedSeq, int expectedTotal) {
        int[] before = requests.clone();
        DiskResult r = s.schedule(requests, head, 200, dir);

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

    // ================================================================ Disk FCFS (R Villanueva)

    static void testFcfsDisk() {
        DiskScheduler fcfs = new FcfsDiskScheduler();
        int[] book = {98, 183, 37, 122, 14, 124, 65, 67};
        checkDisk("fcfs-disk/textbook", fcfs, book, 53, Direction.UP, book.clone(), 640);
        checkDisk("fcfs-disk/head at 0", fcfs, new int[] {0, 50, 10}, 0, Direction.UP,
                new int[] {0, 50, 10}, 90);
        checkDisk("fcfs-disk/head at N-1", fcfs, new int[] {199, 0}, 199, Direction.UP,
                new int[] {199, 0}, 199);
        checkDisk("fcfs-disk/duplicates", fcfs, new int[] {70, 70, 30}, 50, Direction.UP,
                new int[] {70, 70, 30}, 60);
        checkDisk("fcfs-disk/request equals head", fcfs, new int[] {50, 80}, 50, Direction.UP,
                new int[] {50, 80}, 30);
        // 20 requests alternating 0 and 190, head at 0: first move is 0, then 19 moves of 190.
        int[] twenty = new int[20];
        for (int i = 0; i < 20; i++)
            twenty[i] = (i % 2 == 0) ? 0 : 190;
        checkDisk("fcfs-disk/20 requests", fcfs, twenty, 0, Direction.UP, twenty.clone(), 19 * 190);
    }

    // ================================================================ LOOK (De Guzman)

    static void testLook() {
        DiskScheduler look = new LookScheduler();
        // Textbook queue, head 53.
        int[] book = {98, 183, 37, 122, 14, 124, 65, 67};
        checkDisk("look/textbook UP", look, book, 53, Direction.UP,
                new int[] {65, 67, 98, 122, 124, 183, 37, 14}, 299);
        checkDisk("look/textbook DOWN", look, book, 53, Direction.DOWN,
                new int[] {37, 14, 65, 67, 98, 122, 124, 183}, 208);
        // Head at the disk edges.
        checkDisk("look/head at 0", look, new int[] {50, 20, 0}, 0, Direction.DOWN,
                new int[] {0, 20, 50}, 50);
        checkDisk("look/head at N-1", look, new int[] {199, 100, 150}, 199, Direction.UP,
                new int[] {199, 150, 100}, 99);
        // Duplicates are served back to back with 0 movement.
        checkDisk("look/duplicates", look, new int[] {70, 30, 70}, 50, Direction.UP,
                new int[] {70, 70, 30}, 60);
        // Request equal to the head is served first with 0 movement.
        checkDisk("look/request equals head", look, new int[] {80, 50, 20}, 50, Direction.DOWN,
                new int[] {50, 20, 80}, 90);
        // No requests in the starting direction: turn around immediately.
        checkDisk("look/none above, UP", look, new int[] {40, 10, 70}, 100, Direction.UP,
                new int[] {70, 40, 10}, 90);
        checkDisk("look/none below, DOWN", look, new int[] {150, 120, 180}, 100, Direction.DOWN,
                new int[] {120, 150, 180}, 80);
        // 20 requests: 0, 10, ..., 190 in scrambled order. Head 95 going UP
        // serves 100..190, then 90..0. Total = (190 - 95) + (190 - 0) = 285.
        int[] twenty = {130, 0, 70, 190, 40, 110, 10, 160, 90, 20,
                        180, 50, 100, 30, 150, 60, 170, 80, 120, 140};
        checkDisk("look/20 requests", look, twenty, 95, Direction.UP,
                new int[] {100, 110, 120, 130, 140, 150, 160, 170, 180, 190,
                           90, 80, 70, 60, 50, 40, 30, 20, 10, 0}, 285);
    }

    // ================================================================ InputValidator (Vergara)

    interface Action {
        void run() throws Exception;
    }

    /** Passes if the action is rejected with an InvalidInputException (and nothing else). */
    static void expectInvalid(String name, Action action) {
        try {
            action.run();
            check(name + " (should have been rejected)", false);
        } catch (InputValidator.InvalidInputException e) {
            check(name + ": \"" + e.getMessage() + "\"", true);
        } catch (Exception e) {
            check(name + " (crashed with " + e + ")", false);
        }
    }

    static void testValidator() {
        // CPU
        expectInvalid("validator/empty field",
                () -> InputValidator.parseProcesses(new String[][] {{"1", "", "3"}}, false));
        expectInvalid("validator/non-numeric",
                () -> InputValidator.parseProcesses(new String[][] {{"1", "abc", "3"}}, false));
        expectInvalid("validator/decimal",
                () -> InputValidator.parseProcesses(new String[][] {{"1", "1.5", "3"}}, false));
        expectInvalid("validator/negative",
                () -> InputValidator.parseProcesses(new String[][] {{"1", "-1", "3"}}, false));
        expectInvalid("validator/huge number",
                () -> InputValidator.parseProcesses(new String[][] {{"1", "99999999999", "3"}}, false));
        expectInvalid("validator/burst 0",
                () -> InputValidator.parseProcesses(new String[][] {{"1", "0", "0"}}, false));
        expectInvalid("validator/duplicate PID",
                () -> InputValidator.parseProcesses(new String[][] {{"1", "0", "3"}, {"1", "1", "2"}}, false));
        expectInvalid("validator/too few processes",
                () -> InputValidator.parseProcesses(new String[0][], false));
        expectInvalid("validator/empty priority",
                () -> InputValidator.parseProcesses(new String[][] {{"1", "0", "3", ""}}, true));

        // Disk
        expectInvalid("validator/N = 0", () -> InputValidator.parseDiskSize("0"));
        expectInvalid("validator/N negative", () -> InputValidator.parseDiskSize("-5"));
        expectInvalid("validator/head outside disk", () -> InputValidator.parseHead("200", 200));
        expectInvalid("validator/request outside disk", () -> InputValidator.parseRequests("10, 200", 200));
        expectInvalid("validator/empty queue", () -> InputValidator.parseRequests("   ", 200));
        expectInvalid("validator/extra comma", () -> InputValidator.parseRequests("10,,20", 200));

        // Valid input is accepted and converted correctly.
        try {
            List<Process> ps = InputValidator.parseProcesses(
                    new String[][] {{" 1 ", "0", "5", "2"}, {"2", "3", "4", "1"}}, true);
            check("validator/valid processes accepted",
                    ps.size() == 2 && ps.get(0).getBurst() == 5 && ps.get(1).getPriority() == 1);
            int[] req = InputValidator.parseRequests(" 98, 183 ,37", 200);
            check("validator/valid requests accepted", Arrays.equals(req, new int[] {98, 183, 37}));
        } catch (Exception e) {
            check("validator/valid input accepted (crashed with " + e + ")", false);
        }
    }
}
