package com.scheduler.simulator.ui;

import com.scheduler.simulator.model.Metrics;
import com.scheduler.simulator.model.ProcessDTO;
import com.scheduler.simulator.model.SimulationResult;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.BoxLayout;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class MetricsDashboardPanel extends JPanel {
    public interface CompareRequestHandler {
        ComparisonPayload requestComparison();
    }

    public static class ComparisonPayload {
        private final String leftAlgorithm;
        private final SimulationResult leftResult;
        private final String rightAlgorithm;
        private final SimulationResult rightResult;

        public ComparisonPayload(String leftAlgorithm, SimulationResult leftResult,
                                 String rightAlgorithm, SimulationResult rightResult) {
            this.leftAlgorithm = leftAlgorithm;
            this.leftResult = leftResult;
            this.rightAlgorithm = rightAlgorithm;
            this.rightResult = rightResult;
        }

        public String getLeftAlgorithm() {
            return leftAlgorithm;
        }

        public SimulationResult getLeftResult() {
            return leftResult;
        }

        public String getRightAlgorithm() {
            return rightAlgorithm;
        }

        public SimulationResult getRightResult() {
            return rightResult;
        }
    }

    private final DefaultTableModel processTableModel;
    private final JLabel avgWaitingCard;
    private final JLabel avgTurnaroundCard;
    private final JLabel cpuUtilCard;
    private final JLabel throughputCard;
    private final JLabel contextSwitchCard;

    private final JButton compareModeButton;
    private final JButton exportButton;

    private CompareRequestHandler compareRequestHandler;
    private ComparisonPayload lastComparison;

    public MetricsDashboardPanel() {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createTitledBorder("Metrics Dashboard"));

        processTableModel = new DefaultTableModel(new Object[]{"PID", "Waiting", "Turnaround", "Response"}, 0);
        JTable processTable = new JTable(processTableModel);

        avgWaitingCard = new JLabel("Avg Waiting: 0.00");
        avgTurnaroundCard = new JLabel("Avg Turnaround: 0.00");
        cpuUtilCard = new JLabel("CPU Util: 0.00%");
        throughputCard = new JLabel("Throughput: 0.00");
        contextSwitchCard = new JLabel("Context Switches: 0");

        JPanel cards = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 4));
        cards.add(avgWaitingCard);
        cards.add(avgTurnaroundCard);
        cards.add(cpuUtilCard);
        cards.add(throughputCard);
        cards.add(contextSwitchCard);

        compareModeButton = new JButton("Compare Mode");
        exportButton = new JButton("Export");

        compareModeButton.addActionListener(event -> openCompareDialog());
        exportButton.addActionListener(event -> exportComparisonToCsv());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.add(compareModeButton);
        actions.add(exportButton);

        JPanel top = new JPanel(new BorderLayout());
        top.add(cards, BorderLayout.CENTER);
        top.add(actions, BorderLayout.EAST);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(processTable), BorderLayout.CENTER);
    }

    public void setCompareRequestHandler(CompareRequestHandler compareRequestHandler) {
        this.compareRequestHandler = compareRequestHandler;
    }

    public void updateFromResult(SimulationResult result) {
        processTableModel.setRowCount(0);
        List<ProcessDTO> processes = result.getProcesses();
        for (ProcessDTO process : processes) {
            processTableModel.addRow(new Object[]{
                    process.getPid(),
                    process.getWaitingTime(),
                    process.getTurnaroundTime(),
                    process.getResponseTime()
            });
        }

        Metrics metrics = result.toMetrics();
        avgWaitingCard.setText(String.format("Avg Waiting: %.2f", metrics.getAvgWaiting()));
        avgTurnaroundCard.setText(String.format("Avg Turnaround: %.2f", metrics.getAvgTurnaround()));
        cpuUtilCard.setText(String.format("CPU Util: %.2f%%", metrics.getCpuUtilisation()));
        throughputCard.setText(String.format("Throughput: %.2f", metrics.getThroughput()));
        contextSwitchCard.setText("Context Switches: " + metrics.getContextSwitches());
    }

    private void openCompareDialog() {
        if (compareRequestHandler == null) {
            JOptionPane.showMessageDialog(this, "Compare handler is not configured.", "Compare", JOptionPane.WARNING_MESSAGE);
            return;
        }

        lastComparison = compareRequestHandler.requestComparison();
        if (lastComparison == null) {
            return;
        }

        JPanel leftPanel = buildMetricsPanel(lastComparison.getLeftAlgorithm(), lastComparison.getLeftResult());
        JPanel rightPanel = buildMetricsPanel(lastComparison.getRightAlgorithm(), lastComparison.getRightResult());
        JPanel winnerPanel = buildWinnerPanel(lastComparison);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        splitPane.setResizeWeight(0.5);

        JPanel dialogContent = new JPanel(new BorderLayout(8, 8));
        dialogContent.add(splitPane, BorderLayout.CENTER);
        dialogContent.add(winnerPanel, BorderLayout.SOUTH);

        JOptionPane.showMessageDialog(this, dialogContent, "Algorithm Comparison", JOptionPane.PLAIN_MESSAGE);
    }

    private JPanel buildMetricsPanel(String title, SimulationResult result) {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBorder(BorderFactory.createTitledBorder(title));

        Map<String, Double> values = new LinkedHashMap<>();
        values.put("Avg Waiting", result.getAvgWaitingTime());
        values.put("Avg Turnaround", result.getAvgTurnaroundTime());
        values.put("CPU Utilisation", result.getCpuUtilisation());
        values.put("Throughput", result.getThroughput());

        StringBuilder text = new StringBuilder();
        for (Map.Entry<String, Double> entry : values.entrySet()) {
            text.append(entry.getKey()).append(": ").append(String.format("%.2f", entry.getValue())).append("\n");
        }
        text.append("Context Switches: ").append(result.getContextSwitches());

        JLabel content = new JLabel("<html>" + text.toString().replace("\n", "<br>") + "</html>");
        panel.add(content, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildWinnerPanel(ComparisonPayload payload) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createTitledBorder("Winners"));

        addWinnerRow(panel, "Avg Waiting", payload.getLeftAlgorithm(), payload.getLeftResult().getAvgWaitingTime(), payload.getRightAlgorithm(), payload.getRightResult().getAvgWaitingTime(), true);
        addWinnerRow(panel, "Avg Turnaround", payload.getLeftAlgorithm(), payload.getLeftResult().getAvgTurnaroundTime(), payload.getRightAlgorithm(), payload.getRightResult().getAvgTurnaroundTime(), true);
        addWinnerRow(panel, "CPU Utilisation", payload.getLeftAlgorithm(), payload.getLeftResult().getCpuUtilisation(), payload.getRightAlgorithm(), payload.getRightResult().getCpuUtilisation(), false);
        addWinnerRow(panel, "Throughput", payload.getLeftAlgorithm(), payload.getLeftResult().getThroughput(), payload.getRightAlgorithm(), payload.getRightResult().getThroughput(), false);
        addWinnerRow(panel, "Context Switches", payload.getLeftAlgorithm(), payload.getLeftResult().getContextSwitches(), payload.getRightAlgorithm(), payload.getRightResult().getContextSwitches(), true);
        return panel;
    }

    private void addWinnerRow(JPanel panel, String metric, String leftName, double leftValue, String rightName, double rightValue, boolean lowerIsBetter) {
        String winner;
        if (leftValue == rightValue) {
            winner = "tie";
        } else if (lowerIsBetter) {
            winner = leftValue < rightValue ? leftName : rightName;
        } else {
            winner = leftValue > rightValue ? leftName : rightName;
        }

        JLabel label = new JLabel(metric + " winner: " + winner + " (" + String.format("%.2f", leftValue) + " vs " + String.format("%.2f", rightValue) + ")");
        label.setForeground(new Color(0, 128, 0));
        panel.add(label);
    }

    private void exportComparisonToCsv() {
        if (lastComparison == null) {
            JOptionPane.showMessageDialog(this, "Run compare mode first.", "Export", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("comparison.csv"));
        int selection = chooser.showSaveDialog(this);
        if (selection != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();
        try (FileWriter writer = new FileWriter(file)) {
            writer.write("metric," + lastComparison.getLeftAlgorithm() + "," + lastComparison.getRightAlgorithm() + ",winner\n");
            writeMetricRow(writer, "avg_waiting", lastComparison.getLeftResult().getAvgWaitingTime(), lastComparison.getRightResult().getAvgWaitingTime(), true);
            writeMetricRow(writer, "avg_turnaround", lastComparison.getLeftResult().getAvgTurnaroundTime(), lastComparison.getRightResult().getAvgTurnaroundTime(), true);
            writeMetricRow(writer, "cpu_utilisation", lastComparison.getLeftResult().getCpuUtilisation(), lastComparison.getRightResult().getCpuUtilisation(), false);
            writeMetricRow(writer, "throughput", lastComparison.getLeftResult().getThroughput(), lastComparison.getRightResult().getThroughput(), false);
            writeMetricRow(writer, "context_switches", lastComparison.getLeftResult().getContextSwitches(), lastComparison.getRightResult().getContextSwitches(), true);

            JOptionPane.showMessageDialog(this, "Comparison exported to " + file.getAbsolutePath(), "Export", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Failed to export CSV: " + ex.getMessage(), "Export", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void writeMetricRow(FileWriter writer, String metric, double left, double right, boolean lowerIsBetter) throws IOException {
        String winner;
        if (left == right) {
            winner = "tie";
        } else if (lowerIsBetter) {
            winner = left < right ? lastComparison.getLeftAlgorithm() : lastComparison.getRightAlgorithm();
        } else {
            winner = left > right ? lastComparison.getLeftAlgorithm() : lastComparison.getRightAlgorithm();
        }
        writer.write(metric + "," + left + "," + right + "," + winner + "\n");
    }
}
