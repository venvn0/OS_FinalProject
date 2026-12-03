package escototo;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import model.CpuResult;
import model.GanttBlock;
import model.Process;
import model.ProcessResult;
import scheduler.CpuScheduler;
import vergara.InputValidator;
import vergara.SampleData;

/**
 * Input and output screen shared by both CPU algorithms. The Priority column
 * only appears when the scheduler uses priority.
 * Owner: Escototo
 */
public class CpuPanel extends JPanel {

    private static final int DEFAULT_PROCESSES = 3;

    private final CpuScheduler scheduler;
    private final boolean usesPriority;

    private final JSpinner countSpinner;
    private final DefaultTableModel inputModel;
    private final JTable inputTable;
    private final GanttChartPanel gantt = new GanttChartPanel();
    private final DefaultTableModel resultModel;
    private final JTextArea summary = new JTextArea(6, 40);

    /**
     * @param scheduler the algorithm to run
     * @param onBack    what to do when "Back to Menu" is pressed
     */
    public CpuPanel(CpuScheduler scheduler, Runnable onBack) {
        this.scheduler = scheduler;
        this.usesPriority = scheduler.usesPriority();
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ---------- Top: title and buttons ----------
        JLabel title = new JLabel("CPU Scheduling: " + scheduler.name());
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));

        countSpinner = new JSpinner(new SpinnerNumberModel(DEFAULT_PROCESSES,
                InputValidator.MIN_PROCESSES, InputValidator.MAX_PROCESSES, 1));
        countSpinner.addChangeListener(e -> resizeTable((Integer) countSpinner.getValue()));

        JButton run = new JButton("Run");
        JButton sample = new JButton("Load Sample Data");
        JButton reset = new JButton("Reset/Clear");
        JButton back = new JButton("Back to Menu");
        run.addActionListener(e -> run());
        sample.addActionListener(e -> loadSample());
        reset.addActionListener(e -> reset());
        back.addActionListener(e -> onBack.run());

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controls.add(new JLabel("Number of processes:"));
        controls.add(countSpinner);
        controls.add(run);
        controls.add(sample);
        controls.add(reset);
        controls.add(back);

        JPanel top = new JPanel(new BorderLayout());
        top.add(title, BorderLayout.NORTH);
        top.add(controls, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        // ---------- Input table ----------
        List<String> inputColumns = new ArrayList<>(List.of("PID", "Arrival Time", "Burst Time"));
        if (usesPriority) {
            inputColumns.add("Priority (lower = higher)");
        }
        inputModel = new DefaultTableModel(inputColumns.toArray(), 0);
        inputTable = new JTable(inputModel);
        inputTable.setRowHeight(22);
        // Save a half-typed cell when the user clicks a button instead of pressing Enter.
        inputTable.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);
        JScrollPane inputScroll = new JScrollPane(inputTable);
        inputScroll.setBorder(BorderFactory.createTitledBorder("Processes (click a cell to edit)"));

        // ---------- Outputs ----------
        JScrollPane ganttScroll = new JScrollPane(gantt,
                JScrollPane.VERTICAL_SCROLLBAR_NEVER, JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        ganttScroll.setBorder(BorderFactory.createTitledBorder("Gantt Chart"));
        ganttScroll.setPreferredSize(new Dimension(600, 125));

        List<String> resultColumns = new ArrayList<>(List.of("PID", "Arrival", "Burst"));
        if (usesPriority) {
            resultColumns.add("Priority");
        }
        resultColumns.addAll(List.of("Completion", "Turnaround", "Waiting", "Response"));
        resultModel = new DefaultTableModel(resultColumns.toArray(), 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // results are read-only
            }
        };
        JTable resultTable = new JTable(resultModel);
        JScrollPane resultScroll = new JScrollPane(resultTable);
        resultScroll.setBorder(BorderFactory.createTitledBorder("Results"));

        summary.setEditable(false);
        summary.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JScrollPane summaryScroll = new JScrollPane(summary);
        summaryScroll.setBorder(BorderFactory.createTitledBorder("Summary"));

        JPanel output = new JPanel(new BorderLayout(5, 5));
        output.add(ganttScroll, BorderLayout.NORTH);
        output.add(resultScroll, BorderLayout.CENTER);
        output.add(summaryScroll, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, inputScroll, output);
        split.setResizeWeight(0.35);
        add(split, BorderLayout.CENTER);

        resizeTable(DEFAULT_PROCESSES);
    }

    /** Adds or removes rows so the table has exactly n rows. New rows get the next PID. */
    private void resizeTable(int n) {
        stopEditing();
        while (inputModel.getRowCount() < n) {
            int pid = inputModel.getRowCount() + 1;
            Object[] row = usesPriority ? new Object[] {String.valueOf(pid), "", "", ""}
                                        : new Object[] {String.valueOf(pid), "", ""};
            inputModel.addRow(row);
        }
        while (inputModel.getRowCount() > n) {
            inputModel.removeRow(inputModel.getRowCount() - 1);
        }
    }

    /** Validates the table, runs the algorithm and shows the results. */
    private void run() {
        stopEditing();
        try {
            List<Process> processes = InputValidator.parseProcesses(readTable(), usesPriority);
            showResult(scheduler.schedule(processes));
        } catch (InputValidator.InvalidInputException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Invalid input",
                    JOptionPane.WARNING_MESSAGE);
        } catch (RuntimeException e) {
            // Should never happen, but the program must not crash.
            JOptionPane.showMessageDialog(this, "Unexpected error: " + e.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Copies the table cells into a String[][] for InputValidator. */
    private String[][] readTable() {
        String[][] rows = new String[inputModel.getRowCount()][inputModel.getColumnCount()];
        for (int r = 0; r < rows.length; r++) {
            for (int c = 0; c < rows[r].length; c++) {
                Object value = inputModel.getValueAt(r, c);
                rows[r][c] = (value == null) ? "" : value.toString();
            }
        }
        return rows;
    }

    private void showResult(CpuResult result) {
        gantt.setBlocks(result.getGantt());

        resultModel.setRowCount(0);
        int sumWaiting = 0, sumTurnaround = 0, sumResponse = 0;
        for (ProcessResult p : result.getProcesses()) {
            List<Object> row = new ArrayList<>(List.of("P" + p.getPid(), p.getArrival(), p.getBurst()));
            if (usesPriority) {
                row.add(p.getPriority());
            }
            row.addAll(List.of(p.getCompletion(), p.getTurnaround(), p.getWaiting(), p.getResponse()));
            resultModel.addRow(row.toArray());
            sumWaiting += p.getWaiting();
            sumTurnaround += p.getTurnaround();
            sumResponse += p.getResponse();
        }

        // Busy time = total time minus the IDLE blocks.
        int idle = 0;
        for (GanttBlock b : result.getGantt()) {
            if (b.isIdle()) {
                idle += b.getEnd() - b.getStart();
            }
        }
        int n = result.getProcesses().size();
        int total = result.getTotalTime();

        // Show the working (e.g. "68 / 5") so results are easy to check against an answer key.
        summary.setText(String.format(
                "Average waiting time    = %d / %d = %.2f%n"
              + "Average turnaround time = %d / %d = %.2f%n"
              + "Average response time   = %d / %d = %.2f%n"
              + "CPU utilization         = %d / %d x 100 = %.2f%%%n"
              + "Throughput              = %d / %d = %.4f processes per time unit",
                sumWaiting, n, result.getAvgWaiting(),
                sumTurnaround, n, result.getAvgTurnaround(),
                sumResponse, n, result.getAvgResponse(),
                total - idle, total, result.getUtilization(),
                n, total, result.getThroughput()));
        summary.setCaretPosition(0);
    }

    private void loadSample() {
        stopEditing();
        String[][] rows = SampleData.cpuRows(usesPriority);
        countSpinner.setValue(rows.length); // also resizes the table
        resizeTable(rows.length);
        for (int r = 0; r < rows.length; r++) {
            for (int c = 0; c < rows[r].length; c++) {
                inputModel.setValueAt(rows[r][c], r, c);
            }
        }
        clearOutput();
    }

    private void reset() {
        stopEditing();
        inputModel.setRowCount(0);           // empty the table...
        countSpinner.setValue(DEFAULT_PROCESSES);
        resizeTable(DEFAULT_PROCESSES);      // ...and refill it with blank rows
        clearOutput();
    }

    private void clearOutput() {
        gantt.setBlocks(new ArrayList<>());
        resultModel.setRowCount(0);
        summary.setText("");
    }

    /** Finishes any cell the user is still typing in, so its value is saved. */
    private void stopEditing() {
        if (inputTable != null && inputTable.isEditing()) {
            inputTable.getCellEditor().stopCellEditing();
        }
    }
}
