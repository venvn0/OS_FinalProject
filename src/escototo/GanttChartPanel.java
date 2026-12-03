package escototo;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Graphics;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;
import model.GanttBlock;

/**
 * Draws the Gantt chart to a time scale: a block's width is proportional to
 * how long it ran. Times are printed under every block boundary.
 * IDLE blocks are grey so they stand out.
 * Owner: Escototo
 */
public class GanttChartPanel extends JPanel {

    private static final int MARGIN = 20;      // empty space left and right
    private static final int BAR_TOP = 15;     // y position of the top of the bars
    private static final int BAR_HEIGHT = 40;
    private static final int MIN_UNIT = 28;    // minimum pixels per time unit, so labels fit

    private List<GanttBlock> blocks = new ArrayList<>();

    public GanttChartPanel() {
        setBackground(Color.WHITE);
    }

    /** Shows a new chart (or an empty one when given an empty list). */
    public void setBlocks(List<GanttBlock> blocks) {
        this.blocks = blocks;
        revalidate(); // the preferred width changed, so the scroll pane must update
        repaint();
    }

    private int totalTime() {
        return blocks.isEmpty() ? 0 : blocks.get(blocks.size() - 1).getEnd();
    }

    @Override
    public Dimension getPreferredSize() {
        // Wide enough for MIN_UNIT pixels per time unit; the scroll pane scrolls if needed.
        return new Dimension(2 * MARGIN + totalTime() * MIN_UNIT, BAR_TOP + BAR_HEIGHT + 30);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        FontMetrics fm = g.getFontMetrics();

        if (blocks.isEmpty()) {
            g.setColor(Color.GRAY);
            g.drawString("Press Run to see the Gantt chart.", MARGIN, BAR_TOP + BAR_HEIGHT / 2);
            return;
        }

        // Pixels per time unit: stretch to fill the panel, but never below MIN_UNIT.
        double unit = Math.max(MIN_UNIT, (getWidth() - 2.0 * MARGIN) / totalTime());

        for (GanttBlock b : blocks) {
            int x1 = MARGIN + (int) Math.round(b.getStart() * unit);
            int x2 = MARGIN + (int) Math.round(b.getEnd() * unit);

            // The bar itself.
            g.setColor(colorFor(b));
            g.fillRect(x1, BAR_TOP, x2 - x1, BAR_HEIGHT);
            g.setColor(Color.DARK_GRAY);
            g.drawRect(x1, BAR_TOP, x2 - x1, BAR_HEIGHT);

            // Label in the middle of the bar: "P1" or "IDLE" (only if it fits).
            String text = b.isIdle() ? "IDLE" : "P" + b.getLabel();
            int textWidth = fm.stringWidth(text);
            if (textWidth < x2 - x1 - 2) {
                g.setColor(Color.BLACK);
                g.drawString(text, (x1 + x2 - textWidth) / 2, BAR_TOP + BAR_HEIGHT / 2 + fm.getAscent() / 2 - 2);
            }

            // Start time under the left edge of the block.
            drawTime(g, fm, b.getStart(), x1);
        }
        // End time of the last block.
        drawTime(g, fm, totalTime(), MARGIN + (int) Math.round(totalTime() * unit));
    }

    private void drawTime(Graphics2D g, FontMetrics fm, int time, int x) {
        String s = String.valueOf(time);
        g.setColor(Color.BLACK);
        g.drawString(s, x - fm.stringWidth(s) / 2, BAR_TOP + BAR_HEIGHT + fm.getAscent() + 4);
    }

    /** Grey for IDLE; otherwise a soft color chosen from the PID, so each process keeps its color. */
    private Color colorFor(GanttBlock b) {
        if (b.isIdle()) {
            return new Color(200, 200, 200);
        }
        int pid;
        try {
            pid = Integer.parseInt(b.getLabel());
        } catch (NumberFormatException e) {
            pid = b.getLabel().hashCode();
        }
        // Multiplying by the golden ratio spreads neighbouring PIDs across the color wheel.
        float hue = (float) ((pid * 0.618033988749895) % 1.0);
        return Color.getHSBColor(Math.abs(hue), 0.35f, 1.0f);
    }
}
