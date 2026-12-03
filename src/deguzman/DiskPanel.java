package deguzman;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import model.Direction;
import model.DiskResult;
import scheduler.DiskScheduler;
import vergara.InputValidator;
import vergara.SampleData;

/**
 * Input and output screen shared by both disk algorithms. The direction
 * selector only appears when the scheduler uses a direction (LOOK).
 * Owner: De Guzman
 */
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

    /**
     * @param scheduler the algorithm to run
     * @param onBack    what to do when "Back to Menu" is pressed
     */
    public DiskPanel(DiskScheduler scheduler, Runnable onBack) {
        this.scheduler = scheduler;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ---------- Top: title, inputs and buttons ----------
        JLabel title = new JLabel("Disk Scheduling: " + scheduler.name());
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row1.add(new JLabel("Request queue (comma-separated):"));
        row1.add(requestsField);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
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
        JPanel row3 = new JPanel(new FlowLayout(FlowLayout.LEFT));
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

        // ---------- Left: summary + steps table ----------
        summary.setEditable(false);
        summary.setLineWrap(true);
        summary.setWrapStyleWord(true);
        summary.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JScrollPane summaryScroll = new JScrollPane(summary);
        summaryScroll.setBorder(BorderFactory.createTitledBorder("Summary"));

        stepModel = new DefaultTableModel(new Object[] {"Step", "From", "To", "Movement"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JScrollPane stepScroll = new JScrollPane(new JTable(stepModel));
        stepScroll.setBorder(BorderFactory.createTitledBorder("Steps"));

        JPanel left = new JPanel(new BorderLayout(5, 5));
        left.add(summaryScroll, BorderLayout.NORTH);
        left.add(stepScroll, BorderLayout.CENTER);

        // ---------- Right: head movement graph ----------
        JScrollPane graphScroll = new JScrollPane(headPath);
        graphScroll.setBorder(BorderFactory.createTitledBorder("Head Movement"));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, graphScroll);
        split.setResizeWeight(0.4);
        left.setMinimumSize(new Dimension(300, 100));
        add(split, BorderLayout.CENTER);

        directionBox.setSelectedItem(Direction.UP);
    }

    /** Validates the inputs, runs the algorithm and shows the results. */
    private void run() {
        try {
            // N first, because the head and requests are checked against it.
            int diskSize = InputValidator.parseDiskSize(sizeField.getText());
            int head = InputValidator.parseHead(headField.getText(), diskSize);
            int[] requests = InputValidator.parseRequests(requestsField.getText(), diskSize);
            Direction direction = (Direction) directionBox.getSelectedItem();

            showResult(scheduler.schedule(requests, head, diskSize, direction), diskSize);
        } catch (InputValidator.InvalidInputException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Invalid input",
                    JOptionPane.WARNING_MESSAGE);
        } catch (RuntimeException e) {
            // Should never happen, but the program must not crash.
            JOptionPane.showMessageDialog(this, "Unexpected error: " + e.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showResult(DiskResult result, int diskSize) {
        int[] seq = result.getSequence();
        int[] moves = result.getMovements();

        // Steps table: where the head came from, where it went, and how far.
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
