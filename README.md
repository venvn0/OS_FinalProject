# CPU and Disk Scheduling Simulator

ICS26012 - Group 04. A Java Swing desktop app that simulates four scheduling algorithms:

- **CPU:** FCFS (non-preemptive) and Priority (preemptive)
- **Disk:** FCFS and LOOK

Repository: https://github.com/venvn0/OS_FinalProject

## Requirements

Java **17** or newer (JDK to build, JRE to run). No other libraries are needed.

## Run

```bash
java -jar Group04Scheduler.jar
```

You can also double-click the JAR on a PC where Java is installed.

## Build the JAR

Git Bash, macOS or Linux:

```bash
mkdir -p out
javac --release 17 -d out $(find src -name "*.java")
echo "Main-Class: app.Main" > manifest.txt
jar cfm Group04Scheduler.jar manifest.txt -C out .
```

Windows Command Prompt:

```bat
mkdir out
dir /s /b src\*.java > sources.txt
javac --release 17 -d out @sources.txt
echo Main-Class: app.Main> manifest.txt
jar cfm Group04Scheduler.jar manifest.txt -C out .
```

## Run the tests

```bash
mkdir -p out
javac --release 17 -d out $(find src test -name "*.java")
java -cp out TestRunner
```

## Who built what

| Member | Algorithm | Also built | Role |
|---|---|---|---|
| Escototo | CPU FCFS | Model classes, interfaces, `CpuMetrics`, `MainMenu`, `AboutDialog`, `CpuPanel`, `GanttChartPanel` | Leader |
| Vergara | Priority (preemptive) | `InputValidator`, `SampleData`, `TestRunner` | Testing Lead |
| R Villanueva | Disk FCFS | – | Documentation Lead |
| De Guzman | LOOK | `DiskPanel`, `HeadPathPanel` | Video Lead |

Each member has their own folder under `src/` (shared code is in `app/`, `model/` and `scheduler/`), and each folder has a README listing what's in it.

## Project layout

```
src/app/            shared: Main (entry point)
src/model/          shared: data classes
src/scheduler/      shared: CpuScheduler and DiskScheduler interfaces
src/escototo/       Escototo: FcfsCpuScheduler, CpuMetrics, MainMenu, AboutDialog, CpuPanel, GanttChartPanel
src/vergara/        Vergara: PriorityScheduler, InputValidator, SampleData
src/villanueva/     R Villanueva: FcfsDiskScheduler
src/deguzman/       De Guzman: LookScheduler, DiskPanel, HeadPathPanel
test/               TestRunner
```

## Conventions

- Time starts at 0 and context-switch time is 0. When no process is ready, the CPU is shown as `IDLE`.
- Ties: earlier arrival first, then lower PID. For Priority, a lower number means higher priority, and only a strictly higher priority preempts.
- Turnaround = completion - arrival. Waiting = turnaround - burst. Response = first run - arrival.
- Utilization = busy time / total time x 100. Throughput = processes / total time, where total time runs from 0 to the last completion.
- Disk: cylinders are 0 to N-1 (default N = 200). LOOK turns at the last pending request. A request equal to the head is served first with 0 movement.
