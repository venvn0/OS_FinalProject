package escototo;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import ui.Theme;

/** Team dialog, styled like a login card: green frame, gray title band, white body. */
public class AboutDialog extends JDialog {

    private static final String[][] MEMBERS = {
        {"Escototo", "CPU FCFS (Non-preemptive)", "Leader"},
        {"Vergara", "Priority (Preemptive)", "Testing Lead"},
        {"R Villanueva", "FCFS (Disk)", "Documentation Lead"},
        {"De Guzman", "LOOK (Disk)", "Video Lead"},
    };

    public AboutDialog(JFrame owner) {
        super(owner, "About", true);

        JLabel title = Theme.centered("About", Font.PLAIN, 30f, Theme.RED);
        JPanel band = new JPanel(new BorderLayout());
        band.setBackground(Theme.LOGIN_GRAY);
        band.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        band.add(title);

        DefaultTableModel model = new DefaultTableModel(MEMBERS,
                new Object[] {"Member", "Algorithm", "Role"}) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(model);
        Theme.styleTable(table);
        table.setRowSelectionAllowed(false);
        table.setFocusable(false);
        table.getColumnModel().getColumn(0).setPreferredWidth(120);
        table.getColumnModel().getColumn(1).setPreferredWidth(230);
        table.getColumnModel().getColumn(2).setPreferredWidth(190);
        JScrollPane scroll = Theme.scroll(table);
        scroll.setPreferredSize(new Dimension(540, table.getRowHeight() * MEMBERS.length + 32));

        JPanel heading = new JPanel(new BorderLayout(0, 2));
        heading.setOpaque(false);
        heading.add(Theme.label("CPU and Disk Scheduling Simulator", Font.BOLD, 15f, Theme.TEXT),
                BorderLayout.NORTH);
        heading.add(Theme.label("ICS26012 \u00b7 Group 04", Font.PLAIN, 12f, Theme.MUTED),
                BorderLayout.SOUTH);

        JButton close = Theme.button("Close", Theme.Kind.PRIMARY);
        close.addActionListener(e -> dispose());
        close.setPreferredSize(new Dimension(540, 32));
        getRootPane().setDefaultButton(close);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        buttons.setOpaque(false);
        buttons.add(close);

        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setBackground(Theme.SURFACE);
        body.setBorder(BorderFactory.createEmptyBorder(20, 24, 22, 24));
        body.add(heading, BorderLayout.NORTH);
        body.add(scroll, BorderLayout.CENTER);
        body.add(buttons, BorderLayout.SOUTH);

        JPanel card = new JPanel(new BorderLayout());
        card.add(band, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);

        JPanel frame = new JPanel(new BorderLayout());
        frame.setBackground(Theme.LOGIN_GREEN);
        frame.setBorder(BorderFactory.createEmptyBorder(22, 22, 22, 22));
        frame.add(card);

        setContentPane(frame);
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }
}
