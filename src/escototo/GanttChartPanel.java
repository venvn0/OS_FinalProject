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

public class GanttChartPanel extends JPanel {

    private static final int MARGIN = 20;
    private static final int BAR_TOP = 15;
    private static final int BAR_HEIGHT = 40;
    private static final int MIN_UNIT = 28;

    private List<GanttBlock> blocks = new ArrayList<>();

    public GanttChartPanel() {
        setBackground(Color.WHITE);
    }

    public void setBlocks(List<GanttBlock> blocks) {
        this.blocks = blocks;
        revalidate();
        repaint();
    }

    private int totalTime() {
        return blocks.isEmpty() ? 0 : blocks.get(blocks.size() - 1).getEnd();
    }

    @Override
    public Dimension getPreferredSize() {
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

        double unit = Math.max(MIN_UNIT, (getWidth() - 2.0 * MARGIN) / totalTime());

        for (GanttBlock b : blocks) {
            int x1 = MARGIN + (int) Math.round(b.getStart() * unit);
            int x2 = MARGIN + (int) Math.round(b.getEnd() * unit);

            g.setColor(colorFor(b));
            g.fillRect(x1, BAR_TOP, x2 - x1, BAR_HEIGHT);
            g.setColor(Color.DARK_GRAY);
            g.drawRect(x1, BAR_TOP, x2 - x1, BAR_HEIGHT);

            String text = b.isIdle() ? "IDLE" : "P" + b.getLabel();
            int textWidth = fm.stringWidth(text);
            if (textWidth < x2 - x1 - 2) {
                g.setColor(Color.BLACK);
                g.drawString(text, (x1 + x2 - textWidth) / 2, BAR_TOP + BAR_HEIGHT / 2 + fm.getAscent() / 2 - 2);
            }

            drawTime(g, fm, b.getStart(), x1);
        }
        drawTime(g, fm, totalTime(), MARGIN + (int) Math.round(totalTime() * unit));
    }

    private void drawTime(Graphics2D g, FontMetrics fm, int time, int x) {
        String s = String.valueOf(time);
        g.setColor(Color.BLACK);
        g.drawString(s, x - fm.stringWidth(s) / 2, BAR_TOP + BAR_HEIGHT + fm.getAscent() + 4);
    }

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
        float hue = (float) ((pid * 0.618033988749895) % 1.0);
        return Color.getHSBColor(Math.abs(hue), 0.35f, 1.0f);
    }
}
