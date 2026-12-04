package deguzman;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import model.Direction;
import model.DiskResult;
import scheduler.DiskScheduler;
import vergara.InputValidator;
import vergara.SampleData;

public class DiskPanel extends JPanel {

    private static final String DEFAULT_SIZE = "200";

    private final DiskScheduler scheduler;

    private final JTextField requestsField = new JTextField(40);
    private final JTextField headField = new JTextField(6);
    private final JTextField sizeField = new JTextField(DEFAULT_SIZE, 6);
    private final JComboBox<Direction> directionBox = new JComboBox<>(Direction.values());

    private final JTextArea summary = new JTextArea(7, 30);
    private final DefaultTableModel stepModel;
    private final HeadPathPanel headPath = new HeadPathPanel();

    public DiskPanel(DiskScheduler scheduler, Runnable onBack) {
        this.scheduler = scheduler;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JLabel title = new JLabel("Disk Scheduling: " + scheduler.name(), SwingConstants.CENTER);

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.CENTER));
        row1.add(new JLabel("Request queue (comma-separated):"));
        row1.add(requestsField);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.CENTER));
        row2.add(new JLabel("Initial head position:"));
        row2.add(headField);
        row2.add(new JLabel("   Disk size N (cylinders 0 to N-1):"));
        row2.add(sizeField);
        if (scheduler.usesDirection()) {
            row2.add(new JLabel("   Direction:"));
            row2.add(directionBox);
        }

        JButton run = new JButton("Run");
        JButton sample = new JButton("Load Sample Data");
        JButton reset = new JButton("Reset/Clear");
        JButton back = new JButton("Back to Menu");
        run.addActionListener(e -> run());
        sample.addActionListener(e -> loadSample());
        reset.addActionListener(e -> reset());
        back.addActionListener(e -> onBack.run());
        JPanel row3 = new JPanel(new FlowLayout(FlowLayout.CENTER));
        row3.add(run);
        row3.add(sample);
        row3.add(reset);
        row3.add(back);

        JPanel top = new JPanel(new GridLayout(0, 1));
        top.add(title);
        top.add(row1);
        top.add(row2);
        top.add(row3);
        add(top, BorderLayout.NORTH);

        summary.setEditable(false);
        summary.setLineWrap(true);
        summary.setWrapStyleWord(true);
        JScrollPane summaryScroll = new JScrollPane(summary);

        stepModel = new DefaultTableModel(new Object[] {"Step", "From", "To", "Movement"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable stepTable = new JTable(stepModel);
        DefaultTableCellRenderer cell = new DefaultTableCellRenderer();
        cell.setHorizontalAlignment(SwingConstants.CENTER);
        stepTable.setDefaultRenderer(Object.class, cell);
        stepTable.setDefaultRenderer(Integer.class, cell);
        JScrollPane stepScroll = new JScrollPane(stepTable);

        JScrollPane graphScroll = new JScrollPane(headPath);

        JPanel left = new JPanel(new GridLayout(2, 1, 5, 5));
        left.add(section("Summary", summaryScroll));
        left.add(section("Steps", stepScroll));

        JPanel center = new JPanel(new GridLayout(1, 2, 5, 5));
        center.add(left);
        center.add(section("Head Movement", graphScroll));
        add(center, BorderLayout.CENTER);

        directionBox.setSelectedItem(Direction.UP);
    }

    private static JPanel section(String name, JComponent content) {
        JPanel p = new JPanel(new BorderLayout());
        p.add(new JLabel(name, SwingConstants.CENTER), BorderLayout.NORTH);
        p.add(content, BorderLayout.CENTER);
        return p;
    }

    private void run() {
        try {
            int diskSize = InputValidator.parseDiskSize(sizeField.getText());
            int head = InputValidator.parseHead(headField.getText(), diskSize);
            int[] requests = InputValidator.parseRequests(requestsField.getText(), diskSize);
            Direction direction = (Direction) directionBox.getSelectedItem();

            showResult(scheduler.schedule(requests, head, diskSize, direction), diskSize);
        } catch (InputValidator.InvalidInputException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Invalid input",
                    JOptionPane.WARNING_MESSAGE);
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(this, "Unexpected error: " + e.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showResult(DiskResult result, int diskSize) {
        int[] seq = result.getSequence();
        int[] moves = result.getMovements();

        stepModel.setRowCount(0);
        int from = result.getInitialHead();
        StringBuilder order = new StringBuilder().append(from);
        for (int i = 0; i < seq.length; i++) {
            stepModel.addRow(new Object[] {i + 1, from, seq[i], moves[i]});
            order.append(" -> ").append(seq[i]);
            from = seq[i];
        }

        summary.setText("Seek sequence: " + order + "\n\n"
                + "Total head movement   = " + result.getTotalMovement() + " cylinders\n"
                + String.format("Average seek distance = %d / %d = %.2f",
                        result.getTotalMovement(), seq.length, result.getAverageSeek()));
        summary.setCaretPosition(0);

        headPath.setResult(result, diskSize);
    }

    private void loadSample() {
        requestsField.setText(SampleData.DISK_REQUESTS);
        headField.setText(SampleData.DISK_HEAD);
        sizeField.setText(SampleData.DISK_SIZE);
        directionBox.setSelectedItem(SampleData.DISK_DIRECTION);
        clearOutput();
    }

    private void reset() {
        requestsField.setText("");
        headField.setText("");
        sizeField.setText(DEFAULT_SIZE);
        directionBox.setSelectedItem(Direction.UP);
        clearOutput();
    }

    private void clearOutput() {
        summary.setText("");
        stepModel.setRowCount(0);
        headPath.setResult(null, 200);
    }
}
