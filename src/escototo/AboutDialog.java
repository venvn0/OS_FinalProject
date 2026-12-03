package escototo;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Shows the group number and each member with the algorithm they built.
 * Owner: Escototo
 */
public class AboutDialog extends JDialog {

    public AboutDialog(JFrame owner) {
        super(owner, "About", true); // true = modal: blocks the menu until closed

        // JLabel understands simple HTML, which gives us a table without extra code.
        JLabel text = new JLabel("<html>"
                + "<h2>CPU and Disk Scheduling Simulator</h2>"
                + "<p>ICS26012 &ndash; <b>Group 04</b></p><br>"
                + "<table border='1' cellpadding='4' cellspacing='0'>"
                + "<tr><th>Member</th><th>Algorithm</th><th>Role</th></tr>"
                + "<tr><td>Escototo</td><td>CPU FCFS (Non-preemptive)</td><td>Leader</td></tr>"
                + "<tr><td>Vergara</td><td>Priority (Preemptive)</td><td>Testing Lead</td></tr>"
                + "<tr><td>R Villanueva</td><td>FCFS (Disk)</td><td>Documentation Lead</td></tr>"
                + "<tr><td>De Guzman</td><td>LOOK (Disk)</td><td>Video Lead</td></tr>"
                + "</table></html>");
        text.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));

        JButton close = new JButton("Close");
        close.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(close);

        setLayout(new BorderLayout());
        add(text, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }
}
