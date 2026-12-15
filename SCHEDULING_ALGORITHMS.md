# How the Scheduling Algorithms Work

This document covers only the code that calculates each schedule. It leaves out the UI, input checks, and display code.

| Algorithm | File | Type |
|---|---|---|
| FCFS (CPU) | `src/escototo/FcfsCpuScheduler.java` | Non-preemptive CPU scheduling |
| Priority (CPU) | `src/vergara/PriorityScheduler.java` | Preemptive CPU scheduling |
| CPU metrics (shared) | `src/escototo/CpuMetrics.java` | Calculates waiting, turnaround and response times from the Gantt chart |
| FCFS (Disk) | `src/villanueva/FcfsDiskScheduler.java` | Disk scheduling in arrival order |
| LOOK (Disk) | `src/deguzman/LookScheduler.java` | Elevator-style disk scheduling |

---

## 1. FCFS CPU Scheduling (Non-preemptive)

**Idea:** Processes run in the order they arrive. Once a process starts, it runs until its burst is finished.

### Step 1: Sort by arrival time (`FcfsCpuScheduler.java:24-30`)

```java
List<Process> order = new ArrayList<>(processes);
order.sort((a, b) -> {
    if (a.getArrival() != b.getArrival()) {
        return Integer.compare(a.getArrival(), b.getArrival());
    }
    return Integer.compare(a.getPid(), b.getPid());
});
```

- The processes are sorted by **arrival time**, earliest first.
- If two processes arrive at the same time, the one with the **lower PID** goes first.

### Step 2: Walk the clock and build the Gantt chart (`FcfsCpuScheduler.java:32-42`)

```java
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
```

- `clock` holds the current time.
- **Idle gap:** If the next process hasn't arrived yet (`clock < arrival`), an **IDLE** block is added and the clock jumps forward to that arrival time.
- **Run the process:** The process starts at `clock` and finishes at `clock + burst`. A Gantt block is added for that span.
- The clock moves to the completion time, and the loop goes on to the next process. Nothing can interrupt a process once it starts, which is what makes this non-preemptive.

### Step 3: Calculate the metrics (`FcfsCpuScheduler.java:44`)

```java
return CpuMetrics.build(processes, gantt);
```

The finished Gantt chart goes to `CpuMetrics` (see section 3).

### Example

| PID | Arrival | Burst |
|---|---|---|
| 1 | 0 | 4 |
| 2 | 1 | 3 |
| 3 | 10 | 2 |

```
| P1 | P2 | IDLE | P3 |
0    4    7      10   12
```

P3 arrives at 10, but the CPU is free at 7. That leaves an idle block from 7 to 10.

---

## 2. Priority CPU Scheduling (Preemptive)

**Idea:** At every time unit, the ready process with the **lowest priority number** (the highest priority) runs. If a process with a better priority arrives, it **preempts** (interrupts) the one that is running.

The simulation moves forward **one time unit (tick) at a time**.

### Step 1: Track the remaining burst time (`PriorityScheduler.java:28-35`)

```java
int[] remaining = new int[n];
int unfinished = 0;
for (int i = 0; i < n; i++) {
    remaining[i] = list.get(i).getBurst();
    if (remaining[i] > 0) {
        unfinished++;
    }
}
```

- `remaining[i]` holds how much CPU time process `i` still needs. It starts at the burst time.
- `unfinished` counts how many processes are still left to run.

### Step 2: The tick-by-tick loop (`PriorityScheduler.java:37-56`)

```java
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
```

- The loop keeps going until every process has finished.
- At each tick, `pickProcess` chooses which process should run right now.
  - If none is ready (`-1`), the tick is recorded as **IDLE**.
  - Otherwise, the tick is recorded with that PID, and its `remaining` time goes down by 1.
- When a process's `remaining` time reaches 0, it is finished. `unfinished` goes down, and `running` is reset to `-1` so the next tick picks a new process.
- `running` remembers which process ran last, so the next tick can decide whether to keep it or preempt it.

### Step 3: Choose the process to run (`PriorityScheduler.java:61-77`)

```java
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
```

- **Ready check:** A process is ready if it has arrived (`arrival <= clock`) and isn't finished (`remaining > 0`).
- **Find the best ready process** using `isBetter` (Step 4).
- **Preemption rule:** If a process is already running, it is replaced only when the best ready process has a **strictly lower** priority number. If the priorities are equal, the running process keeps the CPU, so a tie never causes a preemption.
- If nothing is running, the best ready process is chosen.

### Step 4: Break ties (`PriorityScheduler.java:79-87`)

```java
private boolean isBetter(Process a, Process b) {
    if (a.getPriority() != b.getPriority()) {
        return a.getPriority() < b.getPriority();
    }
    if (a.getArrival() != b.getArrival()) {
        return a.getArrival() < b.getArrival();
    }
    return a.getPid() < b.getPid();
}
```

The tie-breakers are applied in order:
1. **Lower priority number** wins.
2. If the priorities are equal, the **earlier arrival** wins.
3. If those are also equal, the **lower PID** wins.

### Step 5: Merge the ticks into Gantt blocks (`PriorityScheduler.java:89-99`)

```java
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
```

- The loop produced one entry per time unit, such as `P1, P2, P2, P3, P3, P3`.
- This method groups **consecutive identical ticks** into one block, such as `P1 [0-1]`, `P2 [1-3]`, `P3 [3-6]`.
- The resulting Gantt chart goes to `CpuMetrics.build` (`PriorityScheduler.java:58`).

### Example

| PID | Arrival | Burst | Priority |
|---|---|---|---|
| 1 | 0 | 5 | 3 |
| 2 | 1 | 2 | 1 |
| 3 | 2 | 3 | 2 |

```
| P1 | P2 | P3 | P1 |
0    1    3    6    10
```

- t=0: Only P1 is ready, so P1 runs.
- t=1: P2 arrives with priority 1, which is better than 3. P2 **preempts** P1.
- t=2: P3 arrives with priority 2. That isn't better than P2's priority 1, so P2 keeps running. P2 finishes at 3.
- t=3: P3 (priority 2) beats P1 (priority 3), so P3 runs until 6.
- t=6: Only P1 is left, so it runs its remaining 4 units and finishes at 10.

---

## 3. CPU Metrics (shared by both CPU algorithms)

`CpuMetrics.build` takes the Gantt chart and calculates each process's results and the averages.

### Per-process formulas (`CpuMetrics.java:18-31`)

```java
int firstRun = findFirstRun(p, gantt);
int completion = findCompletion(p, gantt);

int turnaround = completion - p.getArrival();
int waiting = turnaround - p.getBurst();
int response = firstRun - p.getArrival();
```

| Metric | Formula |
|---|---|
| Completion Time | End of the process's **last** Gantt block |
| Turnaround Time | Completion − Arrival |
| Waiting Time | Turnaround − Burst |
| Response Time | Start of the **first** Gantt block − Arrival |

- `findFirstRun` (`CpuMetrics.java:58-66`) returns the start time of the first block with this PID.
- `findCompletion` (`CpuMetrics.java:68-77`) returns the end time of the last block with this PID. A preempted process can have several blocks, so the last one is used.

### Averages, CPU utilization and throughput (`CpuMetrics.java:34-52`)

```java
int totalTime = findTotalTime(gantt);   // end of the last Gantt block
int busyTime = findBusyTime(gantt);     // sum of all non-IDLE block lengths

avgWaiting = totalWaiting / count;
avgTurnaround = totalTurnaround / count;
avgResponse = totalResponse / count;

utilization = (double) busyTime / totalTime * 100;
throughput = (double) count / totalTime;
```

| Metric | Formula |
|---|---|
| Average WT / TAT / RT | Sum ÷ number of processes |
| CPU Utilization | (busy time ÷ total time) × 100 |
| Throughput | Number of processes ÷ total time |

- `findTotalTime` (`CpuMetrics.java:79-84`) returns the end of the last Gantt block.
- `findBusyTime` (`CpuMetrics.java:86-94`) adds up the lengths of every block that is **not** IDLE.

---

## 4. FCFS Disk Scheduling

**Idea:** The disk head serves requests in the exact order they were entered.

### Step 1: Use the requests as they are (`FcfsDiskScheduler.java:22`)

```java
int[] sequence = Arrays.copyOf(requests, requests.length);
```

The service order is the input order. Nothing is sorted.

### Step 2: Calculate the head movement (`FcfsDiskScheduler.java:24-33`)

```java
int[] movements = new int[sequence.length];
int current = initialHead;
int total = 0;
for (int i = 0; i < sequence.length; i++) {
    movements[i] = Math.abs(current - sequence[i]);
    total += movements[i];
    current = sequence[i];
}

double average = sequence.length > 0 ? (double) total / sequence.length : 0;
```

- The head starts at `initialHead`.
- For each request, the movement is `|current position − request|`.
- That movement is added to `total`, and the head moves to the request.
- **Average seek time** = total movement ÷ number of requests.

### Example

Head = 53, requests = `98, 183, 37, 122, 14, 124, 65, 67`

| From → To | Movement |
|---|---|
| 53 → 98 | 45 |
| 98 → 183 | 85 |
| 183 → 37 | 146 |
| 37 → 122 | 85 |
| 122 → 14 | 108 |
| 14 → 124 | 110 |
| 124 → 65 | 59 |
| 65 → 67 | 2 |
| **Total** | **640** |

Average = 640 ÷ 8 = **80.00**

---

## 5. LOOK Disk Scheduling

**Idea:** The head moves in one direction and serves every request on the way. It turns around at the **last request** in that direction, not at the edge of the disk, and then serves the rest on the way back.

### Step 1: Sort the requests (`LookScheduler.java:22-23`)

```java
int[] sorted = Arrays.copyOf(requests, requests.length);
Arrays.sort(sorted);
```

Sorting makes it easy to sweep through the requests in increasing or decreasing order.

### Step 2: Build the service order from the direction (`LookScheduler.java:28-50`)

**Direction UP:**
```java
for (int i = 0; i < sorted.length; i++) {
    if (sorted[i] >= initialHead) {
        sequence[next++] = sorted[i];
    }
}
for (int i = sorted.length - 1; i >= 0; i--) {
    if (sorted[i] < initialHead) {
        sequence[next++] = sorted[i];
    }
}
```
1. Going up: serve every request **≥ head**, from smallest to largest.
2. Turn around at the largest request and serve every request **< head**, from largest to smallest.

**Direction DOWN:**
```java
for (int i = sorted.length - 1; i >= 0; i--) {
    if (sorted[i] <= initialHead) {
        sequence[next++] = sorted[i];
    }
}
for (int i = 0; i < sorted.length; i++) {
    if (sorted[i] > initialHead) {
        sequence[next++] = sorted[i];
    }
}
```
1. Going down: serve every request **≤ head**, from largest to smallest.
2. Turn around at the smallest request and serve every request **> head**, from smallest to largest.

A request at the head's exact position is served first in both directions: `>=` in UP and `<=` in DOWN.

`diskSize` is never used to move the head. This is the difference between LOOK and SCAN: SCAN travels all the way to cylinder 0 or N−1 before turning around.

### Step 3: Calculate the head movement (`LookScheduler.java:52-61`)

```java
int[] movements = new int[sequence.length];
int current = initialHead;
int total = 0;
for (int i = 0; i < sequence.length; i++) {
    movements[i] = Math.abs(current - sequence[i]);
    total += movements[i];
    current = sequence[i];
}

double average = sequence.length > 0 ? (double) total / sequence.length : 0;
```

This is the same movement calculation as FCFS Disk: add up `|current − next|` for each step, then divide by the number of requests.

### Example

Head = 53, Direction = UP, requests = `98, 183, 37, 122, 14, 124, 65, 67`

Sorted: `14, 37, 65, 67, 98, 122, 124, 183`

- Going up (≥ 53): `65, 67, 98, 122, 124, 183`
- Coming back down (< 53): `37, 14`

| From → To | Movement |
|---|---|
| 53 → 65 | 12 |
| 65 → 67 | 2 |
| 67 → 98 | 31 |
| 98 → 122 | 24 |
| 122 → 124 | 2 |
| 124 → 183 | 59 |
| 183 → 37 | 146 |
| 37 → 14 | 23 |
| **Total** | **299** |

Average = 299 ÷ 8 = **37.38**

With the same input, LOOK moves the head 299 cylinders and FCFS moves it 640. LOOK avoids FCFS's back-and-forth zig-zagging.
