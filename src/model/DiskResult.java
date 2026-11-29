package model;

/**
 * Output of a disk scheduler.
 * sequence[i] is the i-th cylinder served; movements[i] is the distance
 * travelled to reach it from the previous position (the initial head for i = 0).
 */
public final class DiskResult {
    private final int initialHead;
    private final int[] sequence;
    private final int[] movements;
    private final int totalMovement;
    private final double averageSeek;

    public DiskResult(int initialHead, int[] sequence, int[] movements,
                      int totalMovement, double averageSeek) {
        this.initialHead = initialHead;
        this.sequence = sequence.clone();
        this.movements = movements.clone();
        this.totalMovement = totalMovement;
        this.averageSeek = averageSeek;
    }

    public int getInitialHead()    { return initialHead; }
    public int[] getSequence()     { return sequence.clone(); }
    public int[] getMovements()    { return movements.clone(); }
    public int getTotalMovement()  { return totalMovement; }
    public double getAverageSeek() { return averageSeek; }
}
