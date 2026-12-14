package deguzman;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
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
import ui.Theme;
import vergara.InputValidator;
import vergara.SampleData;

public class DiskPanel extends JPanel {

    private static final String DEFAULT_SIZE = "200";

    private final DiskScheduler scheduler;

    private final JTextField requestsField = new JTextField(40);
    private final JTextField headField = new JTextField(6);
    private final JTextField sizeField = new JTextField(DEFAULT_SIZE, 6);
    private final JComboBox<Direction> directionBox = new JComboBox<>(Direction.values());

    private final Theme.StatTile totalTile = new Theme.StatTile("Total Head Movement", Theme.ORANGE);
    private final Theme.StatTile averageTile = new Theme.StatTile("Average Seek Distance", Theme.BLUE);
    private final Theme.StatTile countTile = new Theme.StatTile("Requests Served", Theme.GREEN);
    private final JTextArea sequence = new JTextArea(2, 30);
    private final DefaultTableModel stepModel;
    private final HeadPathPanel headPath = new HeadPathPanel();

    public DiskPanel(DiskScheduler scheduler) {
        this.scheduler = scheduler;
        setLayout(new BorderLayout());

        // ---- inputs
        for (JTextField f : new JTextField[] {requestsField, headField, sizeField}) {
            Theme.styleInput(f);
        }
        requestsField.setToolTipText("Cylinder numbers separated by commas, e.g. 98, 183, 37");
        directionBox.setPreferredSize(new Dimension(90, 30));

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(0, 0, 4, 12);
        c.gridy = 0;
        c.gridx = 0;
        form.add(caption("Request queue (comma-separated)"), c);
        c.gridx = 1;
        form.add(caption("Initial head"), c);
        c.gridx = 2;
        form.add(caption("Disk size N (0 to N-1)"), c);
        if (scheduler.usesDirection()) {
            c.gridx = 3;
            form.add(caption("Direction"), c);
        }

        c.gridy = 1;
        c.insets = new Insets(0, 0, 0, 12);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0;
        c.weightx = 1;
        form.add(requestsField, c);
        c.weightx = 0;
        c.gridx = 1;
        form.add(headField, c);
        c.gridx = 2;
        form.add(sizeField, c);
        if (scheduler.usesDirection()) {
            c.gridx = 3;
            form.add(directionBox, c);
        }

        JButton run = Theme.button("Run", Theme.Kind.PRIMARY);
        JButton sample = Theme.button("Load Sample Data", Theme.Kind.SECONDARY);
        JButton reset = Theme.button("Reset", Theme.Kind.SECONDARY);
        run.addActionListener(e -> run());
        sample.addActionListener(e -> loadSample());
        reset.addActionListener(e -> reset());
        requestsField.addActionListener(e -> run());
        headField.addActionListener(e -> run());
        sizeField.addActionListener(e -> run());

        JPanel buttons = Theme.toolbar(FlowLayout.RIGHT);
        buttons.add(sample);
        buttons.add(reset);
        buttons.add(run);
        c.gridx = 4;
        c.gridy = 1;
        c.fill = GridBagConstraints.NONE;
        c.insets = new Insets(0, 4, 0, 0);
        form.add(buttons, c);

        Theme.Card inputCard = new Theme.Card(null, form);

        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setOpaque(false);
        top.add(inputCard, BorderLayout.NORTH);
        top.add(Theme.tileRow(totalTile, averageTile, countTile), BorderLayout.CENTER);

        // ---- seek sequence + steps
        sequence.setEditable(false);
        sequence.setLineWrap(true);
        sequence.setWrapStyleWord(true);
        sequence.setOpaque(false);
        sequence.setFont(Theme.font(Font.PLAIN, 13f));
        sequence.setForeground(Theme.TEXT);
        sequence.setBorder(null);

        stepModel = new DefaultTableModel(new Object[] {"Step", "From", "To", "Movement"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable steps = new JTable(stepModel);
        Theme.styleTable(steps);

        JPanel left = new JPanel(new BorderLayout(0, 12));
        left.setOpaque(false);
        left.add(new Theme.Card("Seek Sequence", sequence), BorderLayout.NORTH);
        left.add(new Theme.Card("Steps", Theme.scroll(steps)), BorderLayout.CENTER);

        JScrollPane graphScroll = new JScrollPane(headPath);
        graphScroll.setBorder(null);
        graphScroll.getViewport().setBackground(Theme.SURFACE);
        graphScroll.getVerticalScrollBar().setUnitIncrement(16);
        Theme.Card graphCard = new Theme.Card("Head Movement", graphScroll);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, graphCard);
        split.setResizeWeight(0.38);
        split.setDividerSize(12);
        split.setOpaque(false);
        split.setBorder(null);
        left.setMinimumSize(new Dimension(300, 100));
        graphCard.setMinimumSize(new Dimension(320, 100));

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setBorder(BorderFactory.createEmptyBorder(14, 16, 16, 16));
        body.add(top, BorderLayout.NORTH);
        body.add(split, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

        directionBox.setSelectedItem(Direction.UP);
        clearOutput();
    }

    private static JLabel caption(String text) {
        return Theme.label(text, Font.BOLD, 12f, Theme.MUTED);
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
            order.append("  \u2192  ").append(seq[i]);
            from = seq[i];
        }

        sequence.setText(order.toString());
        totalTile.set(result.getTotalMovement() + " cyl", "sum of all movements");
        averageTile.set(String.format("%.2f", result.getAverageSeek()),
                String.format("%d / %d", result.getTotalMovement(), seq.length));
        countTile.set(String.valueOf(seq.length), "start at cylinder " + result.getInitialHead());

        headPath.setResult(result, diskSize);
    }

    private void loadSample() {
        SampleData.DiskSample sample = SampleData.disk();
        requestsField.setText(sample.requests);
        headField.setText(sample.head);
        sizeField.setText(sample.size);
        directionBox.setSelectedItem(sample.direction);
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
        sequence.setText("Press Run to see the order the head visits each cylinder.");
        totalTile.clear();
        averageTile.clear();
        countTile.clear();
        stepModel.setRowCount(0);
        headPath.setResult(null, 200);
    }
}
