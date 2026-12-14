package escototo;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import deguzman.DiskPanel;
import deguzman.LookScheduler;
import ui.Theme;
import vergara.PriorityScheduler;
import villanueva.FcfsDiskScheduler;

/** Main window: dark top bar, and either the dashboard or one simulator screen below it. */
public class MainMenu extends JFrame {

    private static final String DASHBOARD = "dashboard";
    private static final String DASHBOARD_TITLE = "Dashboard";

    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final JLabel pageTitle = Theme.label("", Font.PLAIN, 14f, Color.WHITE);
    private final JButton back = Theme.button("\u2190  Back", Theme.Kind.DARK);

    public MainMenu() {
        super("Group 04 - CPU and Disk Scheduling Simulator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Each screen is built once, so inputs survive going back to the dashboard.
        content.add(buildDashboard(), DASHBOARD);
        content.add(new CpuPanel(new FcfsCpuScheduler()), "cpu-fcfs");
        content.add(new CpuPanel(new PriorityScheduler()), "cpu-priority");
        content.add(new DiskPanel(new FcfsDiskScheduler()), "disk-fcfs");
        content.add(new DiskPanel(new LookScheduler()), "disk-look");

        JPanel root = new JPanel(new BorderLayout());
        root.add(buildTopBar(), BorderLayout.NORTH);
        root.add(content, BorderLayout.CENTER);
        setContentPane(root);

        show(DASHBOARD, DASHBOARD_TITLE);

        setMinimumSize(new Dimension(900, 640));
        setSize(1180, 800);
        setLocationRelativeTo(null);
    }

    private JComponent buildTopBar() {
        back.addActionListener(e -> show(DASHBOARD, DASHBOARD_TITLE));

        // BorderLayout skips the gap when Back is hidden, and keeps the title centered vertically.
        JPanel left = new JPanel(new BorderLayout(14, 0));
        left.setOpaque(false);
        left.add(back, BorderLayout.WEST);
        left.add(pageTitle, BorderLayout.CENTER);

        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Theme.TOPBAR);
        bar.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 6));
        bar.setPreferredSize(new Dimension(0, 48));
        bar.add(left, BorderLayout.WEST);

        JLabel close = Theme.label("\u00d7", Font.PLAIN, 26f, Color.WHITE);
        close.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
        close.setToolTipText("Exit");
        close.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        close.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                System.exit(0);
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                close.setForeground(Theme.RED);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                close.setForeground(Color.WHITE);
            }
        });
        bar.add(close, BorderLayout.EAST);
        return bar;
    }

    private JComponent buildDashboard() {
        JPanel grid = new JPanel(new GridLayout(2, 3, 28, 28));
        grid.setOpaque(false);
        grid.add(tile("CPU \u00b7 FCFS", Theme.ORANGE, "FCFS",
                "Non-preemptive \u00b7 runs in arrival order",
                () -> show("cpu-fcfs", "CPU Scheduling \u2013 FCFS (Non-preemptive)")));
        grid.add(tile("CPU \u00b7 Priority", Theme.BLUE, "Priority",
                "Preemptive \u00b7 lower number runs first",
                () -> show("cpu-priority", "CPU Scheduling \u2013 Priority (Preemptive)")));
        grid.add(tile("Disk \u00b7 FCFS", Theme.GREEN, "FCFS",
                "Serves requests in arrival order",
                () -> show("disk-fcfs", "Disk Scheduling \u2013 FCFS")));
        grid.add(tile("Disk \u00b7 LOOK", Theme.SLATE, "LOOK",
                "Sweeps, reversing at the last request",
                () -> show("disk-look", "Disk Scheduling \u2013 LOOK")));
        grid.add(tile("About", Theme.YELLOW, "Group 04", "ICS26012 team and roles",
                () -> new AboutDialog(this).setVisible(true)));
        grid.add(tile("Exit", Theme.PURPLE, "Quit", "Close the simulator", () -> System.exit(0)));

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.add(Theme.label("CPU and Disk Scheduling Simulator", Font.PLAIN, 22f, Theme.TEXT));
        heading.add(Box.createVerticalStrut(4));
        heading.add(Theme.label("Pick an algorithm to enter a workload and see how it is scheduled.",
                Font.PLAIN, 13f, Theme.MUTED));

        JPanel top = new JPanel(new BorderLayout(0, 26));
        top.setOpaque(false);
        top.add(heading, BorderLayout.NORTH);
        top.add(grid, BorderLayout.CENTER);

        JPanel page = new JPanel(new BorderLayout());
        page.setBorder(BorderFactory.createEmptyBorder(28, 30, 28, 30));
        page.add(top, BorderLayout.NORTH);
        return page;
    }

    private static Theme.StatTile tile(String caption, Color color, String value, String detail,
            Runnable action) {
        Theme.StatTile t = new Theme.StatTile(caption, color).onClick(action);
        t.set(value, detail);
        t.setPreferredSize(new Dimension(230, 130));
        return t;
    }

    private void show(String card, String title) {
        cards.show(content, card);
        pageTitle.setText(title);
        back.setVisible(!DASHBOARD.equals(card));
    }
}
