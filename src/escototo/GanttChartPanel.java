package escototo;

import java.awt.BasicStroke;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;
import model.GanttBlock;
import ui.Theme;

public class GanttChartPanel extends JPanel {

    private static final int MARGIN = 12;
    private static final int BAR_TOP = 6;
    private static final int BAR_HEIGHT = 44;
    private static final int MIN_UNIT = 30;

    private static final Font LABEL_FONT = Theme.font(Font.BOLD, 13f);
    private static final Font TIME_FONT = Theme.font(Font.PLAIN, 12f);

    private List<GanttBlock> blocks = new ArrayList<>();

    public GanttChartPanel() {
        setBackground(Theme.SURFACE);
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
        return new Dimension(2 * MARGIN + totalTime() * MIN_UNIT, BAR_TOP + BAR_HEIGHT + 28);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = Theme.smooth(g0);

        if (blocks.isEmpty()) {
            g.setFont(Theme.font(Font.PLAIN, 13f));
            g.setColor(Theme.MUTED);
            g.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f,
                    new float[] {5f, 4f}, 0f));
            g.drawRect(MARGIN, BAR_TOP, getWidth() - 2 * MARGIN - 1, BAR_HEIGHT);
            String msg = "Press Run to see the Gantt chart.";
            FontMetrics fm = g.getFontMetrics();
            g.drawString(msg, (getWidth() - fm.stringWidth(msg)) / 2,
                    BAR_TOP + (BAR_HEIGHT + fm.getAscent()) / 2 - 2);
            g.dispose();
            return;
        }

        double unit = Math.max(MIN_UNIT, (getWidth() - 2.0 * MARGIN) / totalTime());
        int left = MARGIN;
        int right = MARGIN + (int) Math.round(totalTime() * unit);

        Graphics2D strip = (Graphics2D) g.create();
        strip.clip(new Rectangle2D.Double(left, BAR_TOP, right - left, BAR_HEIGHT));
        for (GanttBlock b : blocks) {
            int x1 = MARGIN + (int) Math.round(b.getStart() * unit);
            int x2 = MARGIN + (int) Math.round(b.getEnd() * unit);
            if (b.isIdle()) {
                paintIdle(strip, x1, x2);
            } else {
                strip.setColor(Theme.processColor(b.getLabel()));
                strip.fillRect(x1, BAR_TOP, x2 - x1, BAR_HEIGHT);
            }
            strip.setColor(Theme.SURFACE);
            strip.setStroke(new BasicStroke(2f));
            strip.drawLine(x1, BAR_TOP, x1, BAR_TOP + BAR_HEIGHT);
        }
        strip.dispose();

        g.setFont(LABEL_FONT);
        FontMetrics fm = g.getFontMetrics();
        for (GanttBlock b : blocks) {
            int x1 = MARGIN + (int) Math.round(b.getStart() * unit);
            int x2 = MARGIN + (int) Math.round(b.getEnd() * unit);
            String text = b.isIdle() ? "Idle" : "P" + b.getLabel();
            int textWidth = fm.stringWidth(text);
            if (textWidth < x2 - x1 - 6) {
                g.setColor(b.isIdle() ? Theme.MUTED : Theme.textOn(Theme.processColor(b.getLabel())));
                g.drawString(text, (x1 + x2 - textWidth) / 2,
                        BAR_TOP + (BAR_HEIGHT + fm.getAscent()) / 2 - 2);
            }
        }

        g.setFont(TIME_FONT);
        fm = g.getFontMetrics();
        for (GanttBlock b : blocks) {
            drawTime(g, fm, b.getStart(), MARGIN + (int) Math.round(b.getStart() * unit));
        }
        drawTime(g, fm, totalTime(), right);
        g.dispose();
    }

    private void paintIdle(Graphics2D g0, int x1, int x2) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setColor(Theme.SURFACE_ALT);
        g.fillRect(x1, BAR_TOP, x2 - x1, BAR_HEIGHT);
        g.clip(new Rectangle2D.Double(x1, BAR_TOP, x2 - x1, BAR_HEIGHT));
        g.setColor(Theme.IDLE);
        g.setStroke(new BasicStroke(1.5f));
        for (int x = x1 - BAR_HEIGHT; x < x2; x += 8) {
            g.drawLine(x, BAR_TOP + BAR_HEIGHT, x + BAR_HEIGHT, BAR_TOP);
        }
        g.dispose();
    }

    private void drawTime(Graphics2D g, FontMetrics fm, int time, int x) {
        g.setColor(Theme.BORDER);
        g.setStroke(new BasicStroke(1f));
        g.drawLine(x, BAR_TOP + BAR_HEIGHT + 2, x, BAR_TOP + BAR_HEIGHT + 6);
        String s = String.valueOf(time);
        int sx = Math.max(0, Math.min(getWidth() - fm.stringWidth(s), x - fm.stringWidth(s) / 2));
        g.setColor(Theme.MUTED);
        g.drawString(s, sx, BAR_TOP + BAR_HEIGHT + 8 + fm.getAscent());
    }
}
