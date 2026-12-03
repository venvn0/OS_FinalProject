package escototo;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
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

/**
 * The main window. It uses a CardLayout: the "menu" card is always there, and
 * the chosen algorithm screen is swapped in as the "work" card.
 * Owner: Escototo
 */
public class MainMenu extends JFrame {

    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);
    private JComponent currentScreen; // the algorithm screen being shown, if any

    public MainMenu() {
        super("Group 04 - CPU and Disk Scheduling Simulator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        root.add(buildMenu(), "menu");
        setContentPane(root);

        setMinimumSize(new Dimension(800, 600));
        setSize(1050, 760);
        setLocationRelativeTo(null); // center on screen
    }

    private JPanel buildMenu() {
        JLabel title = new JLabel("CPU and Disk Scheduling Simulator", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 24f));
        JLabel subtitle = new JLabel("ICS26012 - Group 04", SwingConstants.CENTER);

        // CPU group
        JPanel cpu = new JPanel(new GridLayout(0, 1, 10, 10));
        cpu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("CPU Scheduling"),
                BorderFactory.createEmptyBorder(10, 15, 15, 15)));
        cpu.add(cpuButton(new FcfsCpuScheduler()));
        cpu.add(cpuButton(new PriorityScheduler()));

        // Disk group
        JPanel disk = new JPanel(new GridLayout(0, 1, 10, 10));
        disk.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Disk Scheduling"),
                BorderFactory.createEmptyBorder(10, 15, 15, 15)));
        disk.add(diskButton(new FcfsDiskScheduler()));
        disk.add(diskButton(new LookScheduler()));

        JPanel groups = new JPanel(new GridLayout(1, 2, 20, 0));
        groups.add(cpu);
        groups.add(disk);

        // Bottom buttons
        JButton about = new JButton("About");
        JButton exit = new JButton("Exit");
        about.addActionListener(e -> new AboutDialog(this).setVisible(true));
        exit.addActionListener(e -> System.exit(0));
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        bottom.add(about);
        bottom.add(exit);

        JPanel header = new JPanel(new GridLayout(2, 1));
        header.add(title);
        header.add(subtitle);

        // GridBagLayout with no constraints keeps the groups at their natural size, centered.
        JPanel center = new JPanel(new GridBagLayout());
        center.add(groups);

        JPanel menu = new JPanel(new BorderLayout(0, 30));
        menu.setBorder(BorderFactory.createEmptyBorder(80, 40, 80, 40));
        menu.add(header, BorderLayout.NORTH);
        menu.add(center, BorderLayout.CENTER);
        menu.add(bottom, BorderLayout.SOUTH);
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
        b.setPreferredSize(new Dimension(260, 50));
        b.setFont(b.getFont().deriveFont(15f));
        return b;
    }

    /** Replaces the work card with a new screen and shows it. A new screen starts with empty inputs. */
    private void showScreen(JComponent screen) {
        if (currentScreen != null) {
            root.remove(currentScreen);
        }
        currentScreen = screen;
        root.add(screen, "work");
        cards.show(root, "work");
    }

    private void showMenu() {
        cards.show(root, "menu");
    }
}
