package escototo;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import deguzman.DiskPanel;
import deguzman.LookScheduler;
import scheduler.CpuScheduler;
import scheduler.DiskScheduler;
import vergara.PriorityScheduler;
import villanueva.FcfsDiskScheduler;

public class MainMenu extends JFrame {

    private static final Dimension MENU_SIZE = new Dimension(320, 330);
    private static final Dimension WORK_SIZE = new Dimension(800, 600);

    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);
    private JComponent currentScreen;

    public MainMenu() {
        super("Group 04 - CPU and Disk Scheduling Simulator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        root.add(buildMenu(), "menu");
        setContentPane(root);

        setMinimumSize(new Dimension(300, 300));
        setSize(MENU_SIZE);
        setLocationRelativeTo(null);
    }

    private JPanel buildMenu() {
        JLabel title = new JLabel("CPU and Disk Scheduling Simulator", SwingConstants.CENTER);
        JLabel subtitle = new JLabel("ICS26012 - Group 04", SwingConstants.CENTER);

        JPanel cpu = new JPanel(new GridLayout(0, 1, 5, 5));
        cpu.setBorder(BorderFactory.createTitledBorder("CPU Scheduling"));
        cpu.add(cpuButton(new FcfsCpuScheduler()));
        cpu.add(cpuButton(new PriorityScheduler()));

        JPanel disk = new JPanel(new GridLayout(0, 1, 5, 5));
        disk.setBorder(BorderFactory.createTitledBorder("Disk Scheduling"));
        disk.add(diskButton(new FcfsDiskScheduler()));
        disk.add(diskButton(new LookScheduler()));

        JPanel groups = new JPanel(new GridLayout(2, 1, 0, 10));
        groups.add(cpu);
        groups.add(disk);

        JPanel header = new JPanel(new GridLayout(2, 1));
        header.add(title);
        header.add(subtitle);

        JPanel center = new JPanel(new GridBagLayout());
        center.add(groups);

        JPanel menu = new JPanel(new BorderLayout(0, 10));
        menu.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        menu.add(header, BorderLayout.NORTH);
        menu.add(center, BorderLayout.CENTER);
        return menu;
    }

    private JButton cpuButton(CpuScheduler scheduler) {
        JButton b = menuButton(scheduler.name());
        b.addActionListener(e -> showScreen(new CpuPanel(scheduler, this::showMenu)));
        return b;
    }

    private JButton diskButton(DiskScheduler scheduler) {
        JButton b = menuButton(scheduler.name());
        b.addActionListener(e -> showScreen(new DiskPanel(scheduler, this::showMenu)));
        return b;
    }

    private JButton menuButton(String text) {
        JButton b = new JButton(text);
        b.setPreferredSize(new Dimension(220, 30));
        return b;
    }

    private void showScreen(JComponent screen) {
        if (currentScreen != null) {
            root.remove(currentScreen);
        }
        currentScreen = screen;
        root.add(screen, "work");
        cards.show(root, "work");
        setSize(WORK_SIZE);
        setLocationRelativeTo(null);
    }

    private void showMenu() {
        cards.show(root, "menu");
        setSize(MENU_SIZE);
        setLocationRelativeTo(null);
    }
}
