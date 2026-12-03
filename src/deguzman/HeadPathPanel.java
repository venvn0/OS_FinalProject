package deguzman;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Graphics;
import java.awt.RenderingHints;
import javax.swing.JPanel;
import model.DiskResult;

/**
 * Draws the disk head movement graph. The cylinder axis (0 to N-1) runs along
 * the top. Each served request is one row lower than the previous one, and a
 * line joins them, starting at the initial head position.
 * Owner: De Guzman
 */
public class HeadPathPanel extends JPanel {

    private static final int LEFT = 30;
    private static final int RIGHT = 40;
    private static final int AXIS_Y = 35;   // y position of the cylinder axis
    private static final int ROW = 28;      // vertical gap between steps

    private DiskResult result;              // null = nothing to draw yet
    private int diskSize = 200;

    public HeadPathPanel() {
        setBackground(Color.WHITE);
    }

    /** Shows a new result. Pass null to clear the graph. */
    public void setResult(DiskResult result, int diskSize) {
        this.result = result;
        this.diskSize = diskSize;
        revalidate(); // the height depends on the number of steps
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        int steps = (result == null) ? 0 : result.getSequence().length;
        return new Dimension(450, AXIS_Y + (steps + 1) * ROW + 20);
    }

    /** Converts a cylinder number to an x pixel position. */
    private int xFor(int cylinder) {
        int width = getWidth() - LEFT - RIGHT;
        if (diskSize <= 1) {
            return LEFT;
        }
        return LEFT + (int) Math.round((double) cylinder * width / (diskSize - 1));
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        FontMetrics fm = g.getFontMetrics();

        if (result == null) {
            g.setColor(Color.GRAY);
            g.drawString("Press Run to see the head movement.", LEFT, AXIS_Y);
            return;
        }

        // ---- Cylinder axis with 5 evenly spaced tick marks (0, 1/4, 1/2, 3/4, N-1) ----
        int max = diskSize - 1;
        g.setColor(Color.BLACK);
        g.drawLine(xFor(0), AXIS_Y, xFor(max), AXIS_Y);
        for (int k = 0; k <= 4; k++) {
            int cylinder = (int) Math.round(max * k / 4.0);
            int x = xFor(cylinder);
            g.drawLine(x, AXIS_Y - 4, x, AXIS_Y + 4);
            String s = String.valueOf(cylinder);
            g.drawString(s, x - fm.stringWidth(s) / 2, AXIS_Y - 8);
        }

        // ---- Points: row 0 is the initial head, row i is the i-th request served ----
        int[] seq = result.getSequence();
        int[] xs = new int[seq.length + 1];
        int[] ys = new int[seq.length + 1];
        xs[0] = xFor(result.getInitialHead());
        ys[0] = AXIS_Y + ROW;
        for (int i = 0; i < seq.length; i++) {
            xs[i + 1] = xFor(seq[i]);
            ys[i + 1] = AXIS_Y + ROW * (i + 2);
        }

        // Path
        g.setColor(new Color(40, 90, 200));
        g.setStroke(new BasicStroke(2f));
        g.drawPolyline(xs, ys, xs.length);

        // Dots and labels (the start point is drawn in red)
        for (int i = 0; i < xs.length; i++) {
            int cylinder = (i == 0) ? result.getInitialHead() : seq[i - 1];
            g.setColor(i == 0 ? Color.RED : new Color(40, 90, 200));
            g.fillOval(xs[i] - 4, ys[i] - 4, 8, 8);
            g.setColor(Color.BLACK);
            String label = (i == 0) ? cylinder + " (start)" : String.valueOf(cylinder);
            // Put the label on whichever side has room.
            int lx = xs[i] + 7;
            if (lx + fm.stringWidth(label) > getWidth() - 2) {
                lx = xs[i] - 7 - fm.stringWidth(label);
            }
            g.drawString(label, lx, ys[i] + fm.getAscent() / 2 - 1);
        }
    }
}
