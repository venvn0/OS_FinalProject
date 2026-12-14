package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Arrays;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.AbstractBorder;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.metal.DefaultMetalTheme;
import javax.swing.plaf.metal.MetalLookAndFeel;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/**
 * Shared colors, fonts and styled components. Flat "metro" style in dark mode: near-black top bar,
 * white content, square corners, and solid colored tiles.
 */
public final class Theme {

    // Chrome
    public static final Color TOPBAR = new Color(0x111111);
    public static final Color RED = new Color(0xE02424);

    // Content
    public static final Color BG = new Color(0x1A1A1A);
    public static final Color SURFACE = new Color(0x242424);
    public static final Color SURFACE_ALT = new Color(0x2A2A2A);
    public static final Color INPUT = new Color(0x1C1C1C);
    public static final Color BORDER = new Color(0x383838);
    public static final Color CONTROL_BORDER = new Color(0x4A4A4A);
    public static final Color TEXT = new Color(0xE6E6E6);
    public static final Color MUTED = new Color(0x9E9E9E);
    public static final Color TABLE_HEADER = new Color(0x333333);
    public static final Color SELECTION = new Color(0x2B3A7A);

    // Tile colors
    public static final Color ORANGE = new Color(0xD35400);
    public static final Color BLUE = new Color(0x4A76BC);
    public static final Color GREEN = new Color(0x2E9E7B);
    public static final Color SLATE = new Color(0x6C7A89);
    public static final Color YELLOW = new Color(0xF1C40F);
    public static final Color PURPLE = new Color(0x8E44AD);

    // Accents
    public static final Color BUTTON = new Color(0x3448F0);
    public static final Color CPU_ACCENT = BUTTON;
    public static final Color DISK_ACCENT = GREEN;
    public static final Color START = new Color(0xE02424);
    public static final Color LOGIN_GREEN = new Color(0x1F6F45);
    public static final Color LOGIN_GRAY = new Color(0x333333);

    /** Fills for process blocks in the Gantt chart. */
    private static final Color[] PALETTE = {
        ORANGE, BLUE, GREEN, PURPLE, YELLOW, SLATE,
        new Color(0xC0392B), new Color(0x16A085), new Color(0xE67E22), new Color(0x2C3E50),
    };
    public static final Color IDLE = new Color(0x4A4A4A);

    private static final String FAMILY = pickFamily();

    private Theme() {
    }

    private static String pickFamily() {
        String[] installed = GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getAvailableFontFamilyNames();
        for (String wanted : new String[] {"Segoe UI", "Helvetica Neue", "Arial"}) {
            if (Arrays.asList(installed).contains(wanted)) {
                return wanted;
            }
        }
        return Font.SANS_SERIF;
    }

    public static Font font(int style, float size) {
        return new Font(FAMILY, style, Math.round(size)).deriveFont(size);
    }

    /**
     * Call once before any window is built. Uses the cross-platform Metal look and feel with a
     * dark color theme, because the Windows look ignores custom colors on scrollbars, spinners
     * and combo boxes.
     */
    public static void install() {
        MetalLookAndFeel.setCurrentTheme(new DarkMetalTheme());
        UIManager.put("swing.boldMetal", Boolean.FALSE);
        try {
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (Exception e) {
            // Fall back to whatever look and feel is active; colors below still apply.
        }

        Font base = font(Font.PLAIN, 13f);
        for (String key : new String[] {"Label.font", "Button.font", "Table.font",
                "TableHeader.font", "TextField.font", "Spinner.font", "ComboBox.font",
                "TextArea.font", "OptionPane.messageFont", "OptionPane.buttonFont",
                "ToolTip.font"}) {
            UIManager.put(key, base);
        }
        UIManager.put("Panel.background", BG);
        UIManager.put("OptionPane.background", BG);
        UIManager.put("OptionPane.messageForeground", TEXT);
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("Button.gradient", null);
        UIManager.put("Button.background", SURFACE_ALT);
        UIManager.put("Button.foreground", TEXT);
        UIManager.put("Button.select", CONTROL_BORDER);
        UIManager.put("TextField.caretForeground", TEXT);
        UIManager.put("FormattedTextField.caretForeground", TEXT);
        UIManager.put("TextArea.caretForeground", TEXT);
        UIManager.put("ToolTip.background", TABLE_HEADER);
        UIManager.put("ToolTip.foreground", TEXT);
        UIManager.put("ToolTip.border", BorderFactory.createLineBorder(CONTROL_BORDER));
        UIManager.put("ScrollPane.background", SURFACE);
        UIManager.put("Viewport.background", SURFACE);
        UIManager.put("ScrollBarUI", FlatScrollBarUI.class.getName());
        UIManager.put("SplitPaneUI", "javax.swing.plaf.basic.BasicSplitPaneUI");
        UIManager.put("SplitPane.background", BG);
        UIManager.put("SplitPaneDivider.border", BorderFactory.createEmptyBorder());
        UIManager.put("SplitPane.border", BorderFactory.createEmptyBorder());
    }

    /** Dark colors for the Metal look and feel (spinners, combo boxes, dialogs, text fields). */
    private static class DarkMetalTheme extends DefaultMetalTheme {
        @Override
        public String getName() {
            return "Dark";
        }

        @Override
        protected ColorUIResource getPrimary1() {
            return new ColorUIResource(BUTTON);
        }

        @Override
        protected ColorUIResource getPrimary2() {
            return new ColorUIResource(0x3A4AB8);
        }

        @Override
        protected ColorUIResource getPrimary3() {
            return new ColorUIResource(SELECTION);
        }

        @Override
        protected ColorUIResource getSecondary1() {
            return new ColorUIResource(CONTROL_BORDER);
        }

        @Override
        protected ColorUIResource getSecondary2() {
            return new ColorUIResource(0x3A3A3A);
        }

        @Override
        protected ColorUIResource getSecondary3() {
            return new ColorUIResource(SURFACE_ALT);
        }

        @Override
        protected ColorUIResource getBlack() {
            return new ColorUIResource(TEXT);
        }

        @Override
        protected ColorUIResource getWhite() {
            return new ColorUIResource(INPUT);
        }
    }

    /** Thin, flat scrollbar with no arrow buttons. */
    public static class FlatScrollBarUI extends BasicScrollBarUI {
        public static ComponentUI createUI(JComponent c) {
            return new FlatScrollBarUI();
        }

        @Override
        protected void installDefaults() {
            super.installDefaults();
            scrollBarWidth = 10;
        }

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return zeroButton();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return zeroButton();
        }

        private static JButton zeroButton() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            b.setMinimumSize(new Dimension(0, 0));
            b.setMaximumSize(new Dimension(0, 0));
            return b;
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, java.awt.Rectangle r) {
            g.setColor(SURFACE);
            g.fillRect(r.x, r.y, r.width, r.height);
        }

        @Override
        protected void paintThumb(Graphics g0, JComponent c, java.awt.Rectangle r) {
            if (r.isEmpty()) {
                return;
            }
            Graphics2D g = smooth(g0);
            g.setColor(isThumbRollover() ? new Color(0x6A6A6A) : new Color(0x4E4E4E));
            g.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 6, 6);
            g.dispose();
        }
    }

    public static Color processColor(String label) {
        int pid;
        try {
            pid = Integer.parseInt(label.trim());
        } catch (NumberFormatException e) {
            pid = label.hashCode();
        }
        return PALETTE[Math.floorMod(pid - 1, PALETTE.length)];
    }

    /** Black or white, whichever reads better on the given fill. */
    public static Color textOn(Color fill) {
        double lum = 0.299 * fill.getRed() + 0.587 * fill.getGreen() + 0.114 * fill.getBlue();
        return lum > 170 ? new Color(0x1A1A1A) : Color.WHITE;
    }

    public static Color tint(Color c, float amount) {
        return new Color(
                Math.round(c.getRed() + (255 - c.getRed()) * amount),
                Math.round(c.getGreen() + (255 - c.getGreen()) * amount),
                Math.round(c.getBlue() + (255 - c.getBlue()) * amount));
    }

    public static Color shade(Color c, float amount) {
        return new Color(
                Math.round(c.getRed() * (1 - amount)),
                Math.round(c.getGreen() * (1 - amount)),
                Math.round(c.getBlue() * (1 - amount)));
    }

    public static Graphics2D smooth(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return g;
    }

    public static JLabel label(String text, int style, float size, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font(style, size));
        l.setForeground(color);
        return l;
    }

    // ----------------------------------------------------------------- buttons

    public enum Kind { PRIMARY, SECONDARY, DARK }

    public static JButton button(String text, Kind kind) {
        return new FlatButton(text, kind);
    }

    /** A flat, square button that looks the same under every look and feel. */
    public static class FlatButton extends JButton {
        private final Kind kind;

        FlatButton(String text, Kind kind) {
            super(text);
            this.kind = kind;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setFont(font(Font.PLAIN, 13f));
            setForeground(kind == Kind.SECONDARY ? TEXT : Color.WHITE);
            setBorder(BorderFactory.createEmptyBorder(7, 18, 7, 18));
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            boolean hover = getModel().isRollover();
            boolean pressed = getModel().isPressed();
            int w = getWidth(), h = getHeight();
            if (kind == Kind.PRIMARY) {
                g.setColor(pressed ? shade(BUTTON, 0.25f) : hover ? shade(BUTTON, 0.12f) : BUTTON);
                g.fillRect(0, 0, w, h);
            } else if (kind == Kind.DARK) {
                g.setColor(pressed ? new Color(0x404040) : hover ? new Color(0x353535)
                        : new Color(0x2A2A2A));
                g.fillRect(0, 0, w, h);
            } else {
                g.setColor(pressed ? new Color(0x444444) : hover ? new Color(0x383838) : SURFACE_ALT);
                g.fillRect(0, 0, w, h);
                g.setColor(CONTROL_BORDER);
                g.drawRect(0, 0, w - 1, h - 1);
            }
            g.dispose();
            super.paintComponent(g0);
        }
    }

    // ------------------------------------------------------------------- cards

    /** Flat white panel with a thin border and an optional title. */
    public static class Card extends JPanel {
        public Card(String title, JComponent content) {
            super(new BorderLayout(0, 8));
            setBackground(SURFACE);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER),
                    BorderFactory.createEmptyBorder(10, 12, 12, 12)));
            if (title != null) {
                add(label(title, Font.BOLD, 14f, TEXT), BorderLayout.NORTH);
            }
            if (content != null) {
                add(content, BorderLayout.CENTER);
            }
        }
    }

    public static JScrollPane scroll(Component view) {
        JScrollPane s = new JScrollPane(view);
        s.setBorder(BorderFactory.createLineBorder(BORDER));
        s.getViewport().setBackground(SURFACE);
        return s;
    }

    // ------------------------------------------------------------------- tiles

    /**
     * Solid colored tile: a lighter strip with the caption, then a large centered value and a
     * small line of text underneath. Used for metrics and for the dashboard shortcuts.
     */
    public static class StatTile extends JPanel {
        private final Color base;
        private final JLabel value;
        private final JLabel detail;
        private final JPanel strip;
        private final JPanel body;

        public StatTile(String caption, Color base) {
            super(new BorderLayout());
            this.base = base;
            Color fg = textOn(base);

            strip = new JPanel(new BorderLayout());
            strip.setBackground(tint(base, 0.14f));
            strip.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
            strip.add(label(caption, Font.PLAIN, 13f, fg), BorderLayout.WEST);

            value = label("\u2014", Font.PLAIN, 24f, fg);
            detail = label(" ", Font.PLAIN, 11f, fg);
            value.setAlignmentX(CENTER_ALIGNMENT);
            detail.setAlignmentX(CENTER_ALIGNMENT);

            body = new JPanel();
            body.setBackground(base);
            body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
            body.setBorder(BorderFactory.createEmptyBorder(10, 8, 10, 8));
            body.add(Box.createVerticalGlue());
            body.add(value);
            body.add(Box.createVerticalStrut(4));
            body.add(detail);
            body.add(Box.createVerticalGlue());

            add(strip, BorderLayout.NORTH);
            add(body, BorderLayout.CENTER);
        }

        public void set(String v, String formula) {
            value.setText(v);
            detail.setText(formula == null || formula.isEmpty() ? " " : formula);
            detail.setToolTipText(formula);
        }

        public void clear() {
            set("\u2014", null);
        }

        /** Makes the whole tile a button that darkens on hover. */
        public StatTile onClick(Runnable action) {
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            MouseAdapter m = new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    paintHover(true);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    if (!contains(e.getPoint())) {
                        paintHover(false);
                    }
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    action.run();
                }
            };
            for (JComponent c : new JComponent[] {this, strip, body}) {
                c.addMouseListener(m);
            }
            return this;
        }

        private void paintHover(boolean on) {
            body.setBackground(on ? shade(base, 0.1f) : base);
            strip.setBackground(on ? base : tint(base, 0.14f));
        }
    }

    public static JPanel tileRow(StatTile... tiles) {
        JPanel row = new JPanel(new GridLayout(1, tiles.length, 12, 0));
        row.setOpaque(false);
        for (StatTile t : tiles) {
            t.setPreferredSize(new Dimension(150, 104));
            row.add(t);
        }
        return row;
    }

    public static JPanel toolbar(int align) {
        JPanel p = new JPanel(new FlowLayout(align, 8, 0));
        p.setOpaque(false);
        return p;
    }

    // ------------------------------------------------------------------ tables

    public static void styleTable(JTable table) {
        table.setRowHeight(26);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(BORDER);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(SELECTION);
        table.setSelectionForeground(TEXT);
        table.setFillsViewportHeight(true);
        table.setBackground(SURFACE);
        table.setForeground(TEXT);

        DefaultTableCellRenderer cells = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                    boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, false, row, col);
                setHorizontalAlignment(CENTER);
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                if (!sel) {
                    setBackground(row % 2 == 0 ? SURFACE : SURFACE_ALT);
                }
                return this;
            }
        };
        table.setDefaultRenderer(Object.class, cells);
        table.setDefaultRenderer(Number.class, cells);
        table.setDefaultRenderer(Integer.class, cells);

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            private final Border line = BorderFactory.createEmptyBorder(6, 3, 6, 3);

            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                    boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, v, false, false, row, col);
                setHorizontalAlignment(CENTER);
                setFont(font(Font.BOLD, 12f));
                setForeground(Color.WHITE);
                setBackground(TABLE_HEADER);
                setOpaque(true);
                setBorder(line);
                setToolTipText(v == null ? null : v.toString());
                return this;
            }
        });
    }

    /** Gives a text field a thin square border that turns blue while focused. */
    public static void styleInput(JComponent field) {
        field.setBorder(BorderFactory.createCompoundBorder(new AbstractBorder() {
            @Override
            public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
                g.setColor(c.hasFocus() ? BUTTON : CONTROL_BORDER);
                g.drawRect(x, y, w - 1, h - 1);
            }

            @Override
            public Insets getBorderInsets(Component c) {
                return new Insets(1, 1, 1, 1);
            }
        }, BorderFactory.createEmptyBorder(5, 7, 5, 7)));
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                field.repaint();
            }
        });
    }

    public static JLabel centered(String text, int style, float size, Color color) {
        JLabel l = label(text, style, size, color);
        l.setHorizontalAlignment(SwingConstants.CENTER);
        return l;
    }
}
