package model;

/** One bar of the Gantt chart: a PID (as text) or "IDLE", from start to end. */
public final class GanttBlock {
    public static final String IDLE = "IDLE";

    private final String label;
    private final int start;
    private final int end;

    public GanttBlock(String label, int start, int end) {
        this.label = label;
        this.start = start;
        this.end = end;
    }

    public String getLabel() { return label; }
    public int getStart()    { return start; }
    public int getEnd()      { return end; }
    public boolean isIdle()  { return IDLE.equals(label); }

    @Override
    public String toString() {
        return label + "[" + start + "-" + end + "]";
    }
}
