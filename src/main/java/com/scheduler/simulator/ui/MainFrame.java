package com.scheduler.simulator.ui;

import com.scheduler.simulator.client.ApiClient;
import com.scheduler.simulator.model.ProcessDTO;
import com.scheduler.simulator.model.SimulationRequest;
import com.scheduler.simulator.model.SimulationResult;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MainFrame extends JFrame {
    private final ApiClient apiClient;

    private final JComboBox<String> algorithmSelector;
    private final JSpinner quantumSpinner;
    private final JTextField levelsField;
    private final JCheckBox preemptiveCheckBox;

    private final ProcessInputPanel processInputPanel;
    private final GanttChartPanel ganttChartPanel;
    private final MetricsDashboardPanel metricsDashboardPanel;
    private final PolicyEditorPanel policyEditorPanel;
    private final JPanel sidebarPanel;

    public MainFrame() {
        super("Thread Scheduler Simulator");
        this.apiClient = new ApiClient();

        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(new Dimension(1360, 860));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        List<String> algorithms = loadAlgorithms();
        algorithmSelector = new JComboBox<>(algorithms.toArray(new String[0]));
        quantumSpinner = new JSpinner();
        quantumSpinner.setValue(2);
        levelsField = new JTextField("4,8,16", 10);
        preemptiveCheckBox = new JCheckBox("Preemptive", true);

        processInputPanel = new ProcessInputPanel();
        ganttChartPanel = new GanttChartPanel();
        metricsDashboardPanel = new MetricsDashboardPanel();
        policyEditorPanel = new PolicyEditorPanel();

        sidebarPanel = new JPanel(new BorderLayout());
        sidebarPanel.add(policyEditorPanel, BorderLayout.CENTER);

        JPanel topBar = buildTopBar();
        add(topBar, BorderLayout.NORTH);

        JSplitPane centerSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                new JScrollPane(processInputPanel),
                ganttChartPanel);
        centerSplit.setResizeWeight(0.3);

        add(centerSplit, BorderLayout.CENTER);
        add(metricsDashboardPanel, BorderLayout.SOUTH);
        add(sidebarPanel, BorderLayout.EAST);

        metricsDashboardPanel.setCompareRequestHandler(this::runComparison);

        algorithmSelector.addActionListener(event -> updatePolicyVisibility());
        updatePolicyVisibility();
    }

    private JPanel buildTopBar() {
        JPanel panel = new JPanel(new BorderLayout());

        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row.add(new JLabel("Algorithm:"));
        row.add(algorithmSelector);
        row.add(new JLabel("Quantum:"));
        row.add(quantumSpinner);
        row.add(new JLabel("Levels:"));
        row.add(levelsField);
        row.add(preemptiveCheckBox);

        JButton runButton = new JButton("Run Simulation");
        runButton.addActionListener(event -> runSimulation());

        JButton toggleSidebarButton = new JButton("Toggle Policy Editor");
        toggleSidebarButton.addActionListener(event -> sidebarPanel.setVisible(!sidebarPanel.isVisible()));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.add(toggleSidebarButton);
        actions.add(runButton);

        panel.add(row, BorderLayout.WEST);
        panel.add(actions, BorderLayout.EAST);
        return panel;
    }

    private List<String> loadAlgorithms() {
        try {
            List<String> fetched = apiClient.fetchAlgorithms();
            if (fetched.isEmpty()) {
                return List.of("round_robin", "priority_preemptive", "priority_non_preemptive", "mlfq", "custom");
            }
            return fetched;
        } catch (RuntimeException ex) {
            return List.of("round_robin", "priority_preemptive", "priority_non_preemptive", "mlfq", "custom");
        }
    }

    private void updatePolicyVisibility() {
        String algorithm = String.valueOf(algorithmSelector.getSelectedItem());
        boolean visible = "custom".equals(algorithm);
        policyEditorPanel.setVisible(visible);
        sidebarPanel.setVisible(visible);
    }

    private void runSimulation() {
        try {
            String algorithm = String.valueOf(algorithmSelector.getSelectedItem());
            List<ProcessDTO> processes = processInputPanel.toProcessList();

            SimulationRequest request = new SimulationRequest();
            request.setAlgorithm(algorithm);
            request.setProcesses(processes);
            request.setParams(buildParamsForAlgorithm(algorithm));

            SimulationResult result = apiClient.sendSimulationRequest(request);
            ganttChartPanel.setEntries(result.getGantt());
            metricsDashboardPanel.updateFromResult(result);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Simulation Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Map<String, Object> buildParamsForAlgorithm(String algorithm) {
        Map<String, Object> params = new HashMap<>();
        params.put("quantum", Integer.parseInt(String.valueOf(quantumSpinner.getValue())));
        params.put("preemptive", preemptiveCheckBox.isSelected());

        List<Integer> levels = new ArrayList<>();
        for (String token : levelsField.getText().split(",")) {
            if (!token.trim().isEmpty()) {
                levels.add(Integer.parseInt(token.trim()));
            }
        }
        params.put("levels", levels);

        if ("custom".equals(algorithm)) {
            if (!policyEditorPanel.validateNonEmpty()) {
                throw new IllegalArgumentException("Custom policy is required.");
            }
            params.put("policy_code", policyEditorPanel.getPolicyCode().trim());
        }

        return params;
    }

    private MetricsDashboardPanel.ComparisonPayload runComparison() {
        try {
            List<ProcessDTO> processes = processInputPanel.toProcessList();
            String left = (String) JOptionPane.showInputDialog(
                    this,
                    "Select first algorithm",
                    "Compare Mode",
                    JOptionPane.PLAIN_MESSAGE,
                    null,
                    loadAlgorithms().toArray(),
                    "round_robin"
            );
            if (left == null) {
                return null;
            }

            String right = (String) JOptionPane.showInputDialog(
                    this,
                    "Select second algorithm",
                    "Compare Mode",
                    JOptionPane.PLAIN_MESSAGE,
                    null,
                    loadAlgorithms().toArray(),
                    "mlfq"
            );
            if (right == null) {
                return null;
            }

            SimulationRequest leftReq = new SimulationRequest(left, processes, buildParamsForAlgorithm(left));
            SimulationRequest rightReq = new SimulationRequest(right, processes, buildParamsForAlgorithm(right));

            SimulationResult leftResult = apiClient.sendSimulationRequest(leftReq);
            SimulationResult rightResult = apiClient.sendSimulationRequest(rightReq);

            return new MetricsDashboardPanel.ComparisonPayload(left, leftResult, right, rightResult);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Compare Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
