package escototo;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import model.CpuResult;
import model.GanttBlock;
import model.Process;
import model.ProcessResult;
import scheduler.CpuScheduler;
import ui.Theme;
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

    private final Theme.StatTile waitingTile = new Theme.StatTile("Avg Waiting Time", Theme.ORANGE);
    private final Theme.StatTile turnaroundTile = new Theme.StatTile("Avg Turnaround Time", Theme.BLUE);
    private final Theme.StatTile responseTile = new Theme.StatTile("Avg Response Time", Theme.GREEN);
    private final Theme.StatTile utilizationTile = new Theme.StatTile("CPU Utilization", Theme.SLATE);
    private final Theme.StatTile throughputTile = new Theme.StatTile("Throughput", Theme.PURPLE);

    public CpuPanel(CpuScheduler scheduler) {
        this.scheduler = scheduler;
        this.usesPriority = scheduler.usesPriority();
        setLayout(new BorderLayout());

        // ---- toolbar
        countSpinner = new JSpinner(new SpinnerNumberModel(DEFAULT_PROCESSES,
                InputValidator.MIN_PROCESSES, InputValidator.MAX_PROCESSES, 1));
        countSpinner.addChangeListener(e -> resizeTable((Integer) countSpinner.getValue()));
        countSpinner.setPreferredSize(new Dimension(64, 30));

        JButton run = Theme.button("Run", Theme.Kind.PRIMARY);
        JButton sample = Theme.button("Load Sample Data", Theme.Kind.SECONDARY);
        JButton reset = Theme.button("Reset", Theme.Kind.SECONDARY);
        run.addActionListener(e -> run());
        sample.addActionListener(e -> loadSample());
        reset.addActionListener(e -> reset());

        JPanel leftTools = Theme.toolbar(FlowLayout.LEFT);
        leftTools.add(Theme.label("Processes", Font.BOLD, 13f, Theme.TEXT));
        leftTools.add(countSpinner);
        leftTools.add(sample);
        leftTools.add(reset);
        JPanel rightTools = Theme.toolbar(FlowLayout.RIGHT);
        rightTools.add(run);

        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);
        toolbar.add(leftTools, BorderLayout.WEST);
        toolbar.add(rightTools, BorderLayout.EAST);
        Theme.Card toolbarCard = new Theme.Card(null, toolbar);
        toolbarCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(8, 4, 8, 4)));

        // ---- input table
        List<String> inputColumns = new ArrayList<>(List.of("PID", "Arrival Time", "Burst Time"));
        if (usesPriority) {
            inputColumns.add("Priority");
        }
        inputModel = new DefaultTableModel(inputColumns.toArray(), 0);
        inputTable = new JTable(inputModel);
        Theme.styleTable(inputTable);
        inputTable.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);
        inputTable.setSurrendersFocusOnKeystroke(true);
        String hint = usesPriority ? "Click a cell to edit \u00b7 lower priority number = higher priority"
                                   : "Click a cell to edit";
        Theme.Card inputCard = new Theme.Card("Processes", Theme.scroll(inputTable));
        inputCard.add(Theme.label(hint, Font.PLAIN, 12f, Theme.MUTED), BorderLayout.SOUTH);

        // ---- results table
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
        Theme.styleTable(resultTable);
        resultTable.getColumnModel().getColumn(0).setCellRenderer(new PidRenderer());
        Theme.Card resultCard = new Theme.Card("Results", Theme.scroll(resultTable));

        JSplitPane tables = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, inputCard, resultCard);
        tables.setResizeWeight(0.35);
        tables.setDividerSize(12);
        tables.setOpaque(false);
        tables.setBorder(null);
        inputCard.setMinimumSize(new Dimension(260, 120));
        resultCard.setMinimumSize(new Dimension(300, 120));
        inputCard.setPreferredSize(new Dimension(usesPriority ? 340 : 290, 260));
        resultCard.setPreferredSize(new Dimension(760, 260));

        // ---- gantt + metrics
        JScrollPane ganttScroll = new JScrollPane(gantt,
                JScrollPane.VERTICAL_SCROLLBAR_NEVER, JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        ganttScroll.setBorder(null);
        ganttScroll.setPreferredSize(new Dimension(600, gantt.getPreferredSize().height + 4));
        Theme.Card ganttCard = new Theme.Card("Gantt Chart", ganttScroll);

        JPanel bottom = new JPanel(new BorderLayout(0, 12));
        bottom.setOpaque(false);
        bottom.add(ganttCard, BorderLayout.NORTH);
        bottom.add(Theme.tileRow(waitingTile, turnaroundTile, responseTile, utilizationTile,
                throughputTile), BorderLayout.CENTER);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setBorder(BorderFactory.createEmptyBorder(14, 16, 16, 16));
        body.add(toolbarCard, BorderLayout.NORTH);
        body.add(tables, BorderLayout.CENTER);
        body.add(bottom, BorderLayout.SOUTH);
        add(body, BorderLayout.CENTER);

        resizeTable(DEFAULT_PROCESSES);
        clearOutput();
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

        waitingTile.set(String.format("%.2f", result.getAvgWaiting()),
                String.format("%d / %d", sumWaiting, n));
        turnaroundTile.set(String.format("%.2f", result.getAvgTurnaround()),
                String.format("%d / %d", sumTurnaround, n));
        responseTile.set(String.format("%.2f", result.getAvgResponse()),
                String.format("%d / %d", sumResponse, n));
        utilizationTile.set(String.format("%.2f%%", result.getUtilization()),
                String.format("%d / %d \u00d7 100", total - idle, total));
        throughputTile.set(String.format("%.4f", result.getThroughput()),
                String.format("%d / %d processes per unit", n, total));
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
        for (Theme.StatTile t : new Theme.StatTile[] {waitingTile, turnaroundTile, responseTile,
                utilizationTile, throughputTile}) {
            t.clear();
        }
    }

    /** Shows the PID with a dot in the same color as its Gantt chart block. */
    private static class PidRenderer extends DefaultTableCellRenderer {
        private Color dot;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                boolean focus, int row, int col) {
            Component c = t.getDefaultRenderer(Object.class)
                    .getTableCellRendererComponent(t, v, sel, focus, row, col);
            setText(v == null ? "" : v.toString());
            setFont(c.getFont().deriveFont(Font.BOLD));
            setBackground(c.getBackground());
            setForeground(c.getForeground());
            setHorizontalAlignment(CENTER);
            setIconTextGap(8);
            dot = (v == null) ? null : Theme.processColor(v.toString().replace("P", ""));
            setIcon(dot == null ? null : new Icon() {
                @Override
                public void paintIcon(Component comp, Graphics g0, int x, int y) {
                    Graphics2D g = Theme.smooth(g0);
                    g.setColor(dot);
                    g.fillOval(x, y, 10, 10);
                    g.dispose();
                }

                @Override
                public int getIconWidth() {
                    return 10;
                }

                @Override
                public int getIconHeight() {
                    return 10;
                }
            });
            return this;
        }
    }

    private void stopEditing() {
        if (inputTable != null && inputTable.isEditing()) {
            inputTable.getCellEditor().stopCellEditing();
        }
    }
}
