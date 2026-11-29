package model;

/**
 * Output of a disk scheduler.
 *
 * Example: head starts at 50, requests are served in the order 90, 10.
 *   sequence  = {90, 10}
 *   movements = {40, 80}   (50 to 90 is 40, then 90 to 10 is 80)
 *   total     = 120, average = 120 / 2 = 60
 */
public class DiskResult {
    private final int initialHead;
    private final int[] sequence;   // cylinders in the order they were served
    private final int[] movements;  // distance moved to reach each one
    private final int totalMovement;
    private final double averageSeek;

    public DiskResult(int initialHead, int[] sequence, int[] movements,
                      int totalMovement, double averageSeek) {
        this.initialHead = initialHead;
        this.sequence = sequence;
        this.movements = movements;
        this.totalMovement = totalMovement;
        this.averageSeek = averageSeek;
    }

    public int getInitialHead()    { return initialHead; }
    public int[] getSequence()     { return sequence; }
    public int[] getMovements()    { return movements; }
    public int getTotalMovement()  { return totalMovement; }
    public double getAverageSeek() { return averageSeek; }
}
