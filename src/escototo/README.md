# Escototo (Leader)

**Algorithm:** CPU FCFS (non-preemptive)

| File | What it does |
|---|---|
| `FcfsCpuScheduler.java` | **CPU FCFS algorithm** |
| `CpuMetrics.java` | Computes every CPU time and average from a Gantt chart, so both CPU algorithms use the same formulas |
| `MainMenu.java` | Main window: the algorithm buttons, About, Exit |
| `AboutDialog.java` | Group number and members |
| `CpuPanel.java` | Input/output screen for both CPU algorithms |
| `GanttChartPanel.java` | Draws the Gantt chart to a time scale |

The shared code that every member uses lives outside this folder:
[`app/`](../app), [`model/`](../model) and [`scheduler/`](../scheduler).
