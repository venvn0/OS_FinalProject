package model;

public class DiskResult {
    private final int initialHead;
    private final int[] sequence;
    private final int[] movements;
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
