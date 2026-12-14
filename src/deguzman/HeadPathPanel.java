package deguzman;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;
import model.DiskResult;
import ui.Theme;

public class HeadPathPanel extends JPanel {

    private static final int LEFT = 44;
    private static final int RIGHT = 40;
    private static final int AXIS_Y = 30;
    private static final int ROW = 30;
    private static final int TICKS = 8;

    private static final Color LINE = Theme.DISK_ACCENT;
    private static final Font AXIS_FONT = Theme.font(Font.PLAIN, 11f);
    private static final Font POINT_FONT = Theme.font(Font.BOLD, 12f);

    private DiskResult result;
    private int diskSize = 200;

    public HeadPathPanel() {
        setBackground(Theme.SURFACE);
    }

    public void setResult(DiskResult result, int diskSize) {
        this.result = result;
        this.diskSize = diskSize;
        revalidate();
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        int steps = (result == null) ? 0 : result.getSequence().length;
        return new Dimension(450, AXIS_Y + (steps + 1) * ROW + 24);
    }

    private int xFor(int cylinder) {
        int width = getWidth() - LEFT - RIGHT;
        if (diskSize <= 1) {
            return LEFT;
        }
        return LEFT + (int) Math.round((double) cylinder * width / (diskSize - 1));
    }

    /** Round tick values (multiples of 1, 2 or 5 x 10^k) plus the last cylinder. */
    private static List<Integer> ticks(int max) {
        double raw = Math.max(1, max / (double) TICKS);
        double pow = Math.pow(10, Math.floor(Math.log10(raw)));
        int step = (int) (raw / pow <= 1 ? pow : raw / pow <= 2 ? 2 * pow
                : raw / pow <= 5 ? 5 * pow : 10 * pow);
        List<Integer> out = new ArrayList<>();
        for (int c = 0; c < max; c += step) {
            if (c == 0 || max - c >= step / 2) {
                out.add(c);
            }
        }
        out.add(max);
        return out;
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = Theme.smooth(g0);

        if (result == null) {
            g.setFont(Theme.font(Font.PLAIN, 13f));
            g.setColor(Theme.MUTED);
            String msg = "Press Run to see the head movement.";
            g.drawString(msg, (getWidth() - g.getFontMetrics().stringWidth(msg)) / 2, 60);
            g.dispose();
            return;
        }

        int[] seq = result.getSequence();
        int bottom = AXIS_Y + ROW * (seq.length + 1) + 8;
        int max = diskSize - 1;

        // Axis with tick labels and faint vertical gridlines.
        g.setFont(AXIS_FONT);
        FontMetrics fm = g.getFontMetrics();
        BasicStroke dashed = new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                10f, new float[] {3f, 4f}, 0f);
        for (int cylinder : ticks(max)) {
            int x = xFor(cylinder);
            g.setColor(Theme.BORDER);
            g.setStroke(dashed);
            g.drawLine(x, AXIS_Y + 6, x, bottom);
            g.setColor(Theme.MUTED);
            String s = String.valueOf(cylinder);
            g.drawString(s, x - fm.stringWidth(s) / 2, AXIS_Y - 8);
        }
        g.setColor(Theme.BORDER);
        g.setStroke(new BasicStroke(1.5f));
        g.drawLine(xFor(0), AXIS_Y, xFor(max), AXIS_Y);

        int[] xs = new int[seq.length + 1];
        int[] ys = new int[seq.length + 1];
        xs[0] = xFor(result.getInitialHead());
        ys[0] = AXIS_Y + ROW;
        for (int i = 0; i < seq.length; i++) {
            xs[i + 1] = xFor(seq[i]);
            ys[i + 1] = AXIS_Y + ROW * (i + 2);
        }

        // Step numbers in the left gutter.
        for (int i = 0; i < xs.length; i++) {
            String s = (i == 0) ? "start" : String.valueOf(i);
            g.setColor(Theme.MUTED);
            g.drawString(s, LEFT - 14 - fm.stringWidth(s), ys[i] + fm.getAscent() / 2 - 1);
        }

        // Soft fill under the path, then the path itself.
        Path2D path = new Path2D.Double();
        path.moveTo(xs[0], ys[0]);
        for (int i = 1; i < xs.length; i++) {
            path.lineTo(xs[i], ys[i]);
        }
        g.setColor(new Color(LINE.getRed(), LINE.getGreen(), LINE.getBlue(), 40));
        g.setStroke(new BasicStroke(7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(path);
        g.setColor(LINE);
        g.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(path);

        g.setFont(POINT_FONT);
        fm = g.getFontMetrics();
        for (int i = 0; i < xs.length; i++) {
            int cylinder = (i == 0) ? result.getInitialHead() : seq[i - 1];
            Color dot = (i == 0) ? Theme.START : LINE;
            int r = (i == 0) ? 6 : 5;
            g.setColor(Theme.SURFACE);
            g.fillOval(xs[i] - r - 2, ys[i] - r - 2, 2 * r + 4, 2 * r + 4);
            g.setColor(dot);
            g.fillOval(xs[i] - r, ys[i] - r, 2 * r, 2 * r);

            String label = String.valueOf(cylinder);
            int lx = xs[i] + 10;
            if (lx + fm.stringWidth(label) > getWidth() - 4) {
                lx = xs[i] - 10 - fm.stringWidth(label);
            }
            g.setColor(i == 0 ? Theme.START : Theme.TEXT);
            g.drawString(label, lx, ys[i] + fm.getAscent() / 2 - 1);
        }
        g.dispose();
    }
}
