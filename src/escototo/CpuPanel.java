package escototo;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import model.CpuResult;
import model.GanttBlock;
import model.Process;
import model.ProcessResult;
import scheduler.CpuScheduler;
import vergara.InputValidator;
import vergara.SampleData;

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

    public CpuPanel(CpuScheduler scheduler, Runnable onBack) {
        this.scheduler = scheduler;
        this.usesPriority = scheduler.usesPriority();
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JLabel title = new JLabel("CPU Scheduling: " + scheduler.name(), SwingConstants.CENTER);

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

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.CENTER));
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

        List<String> inputColumns = new ArrayList<>(List.of("PID", "Arrival Time", "Burst Time"));
        if (usesPriority) {
            inputColumns.add("Priority (lower = higher)");
        }
        inputModel = new DefaultTableModel(inputColumns.toArray(), 0);
        inputTable = new JTable(inputModel);
        inputTable.setRowHeight(22);
        centerCells(inputTable);
        inputTable.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);
        JScrollPane inputScroll = new JScrollPane(inputTable);

        JScrollPane ganttScroll = new JScrollPane(gantt,
                JScrollPane.VERTICAL_SCROLLBAR_NEVER, JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        ganttScroll.setPreferredSize(new Dimension(600, 100));

        List<String> resultColumns = new ArrayList<>(List.of("PID", "Arrival", "Burst"));
        if (usesPriority) {
            resultColumns.add("Priority");
        }
        resultColumns.addAll(List.of("Completion", "Turnaround", "Waiting", "Response"));
        resultModel = new DefaultTableModel(resultColumns.toArray(), 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable resultTable = new JTable(resultModel);
        centerCells(resultTable);
        JScrollPane resultScroll = new JScrollPane(resultTable);

        summary.setEditable(false);
        JScrollPane summaryScroll = new JScrollPane(summary);

        JPanel center = new JPanel(new GridLayout(0, 1, 5, 5));
        center.add(section("Processes (click a cell to edit)", inputScroll));
        center.add(section("Gantt Chart", ganttScroll));
        center.add(section("Results", resultScroll));
        center.add(section("Summary", summaryScroll));
        add(center, BorderLayout.CENTER);

        resizeTable(DEFAULT_PROCESSES);
    }

    private static void centerCells(JTable table) {
        DefaultTableCellRenderer r = new DefaultTableCellRenderer();
        r.setHorizontalAlignment(SwingConstants.CENTER);
        table.setDefaultRenderer(Object.class, r);
    }

    private static JPanel section(String name, JComponent content) {
        JPanel p = new JPanel(new BorderLayout());
        p.add(new JLabel(name, SwingConstants.CENTER), BorderLayout.NORTH);
        p.add(content, BorderLayout.CENTER);
        return p;
    }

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

    private void run() {
        stopEditing();
        try {
            List<Process> processes = InputValidator.parseProcesses(readTable(), usesPriority);
            showResult(scheduler.schedule(processes));
        } catch (InputValidator.InvalidInputException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Invalid input",
                    JOptionPane.WARNING_MESSAGE);
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(this, "Unexpected error: " + e.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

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

        int idle = 0;
        for (GanttBlock b : result.getGantt()) {
            if (b.isIdle()) {
                idle += b.getEnd() - b.getStart();
            }
        }
        int n = result.getProcesses().size();
        int total = result.getTotalTime();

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
        countSpinner.setValue(rows.length);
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
        inputModel.setRowCount(0);
        countSpinner.setValue(DEFAULT_PROCESSES);
        resizeTable(DEFAULT_PROCESSES);
        clearOutput();
    }

    private void clearOutput() {
        gantt.setBlocks(new ArrayList<>());
        resultModel.setRowCount(0);
        summary.setText("");
    }

    private void stopEditing() {
        if (inputTable != null && inputTable.isEditing()) {
            inputTable.getCellEditor().stopCellEditing();
        }
    }
}
