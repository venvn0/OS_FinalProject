# model (shared)

Plain data classes used by every member. No logic and no Swing.

| File | What it does |
|---|---|
| `Process.java` | One input process: PID, arrival, burst, priority |
| `GanttBlock.java` | One Gantt bar: PID or `IDLE`, start, end |
| `ProcessResult.java` | One results row: completion, turnaround, waiting, response |
| `CpuResult.java` | What a CPU scheduler returns |
| `DiskResult.java` | What a disk scheduler returns |
| `Direction.java` | `UP` / `DOWN` for LOOK |
