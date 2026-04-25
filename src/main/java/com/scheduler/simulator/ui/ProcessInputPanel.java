package com.scheduler.simulator.ui;

import com.scheduler.simulator.model.ProcessDTO;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.event.TableModelEvent;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

public class ProcessInputPanel extends JPanel {
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JLabel validationLabel;

    public ProcessInputPanel() {
        super(new BorderLayout(8, 8));
        tableModel = new DefaultTableModel(new Object[]{"PID", "Arrival", "Burst", "Priority"}, 0);
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        validationLabel = new JLabel(" ", SwingConstants.LEFT);
        validationLabel.setForeground(Color.RED);

        JButton addRowButton = new JButton("Add Row");
        addRowButton.addActionListener(event -> tableModel.addRow(new Object[]{0, 0, 1, 0}));

        JButton deleteRowButton = new JButton("Delete Row");
        deleteRowButton.addActionListener(event -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                tableModel.removeRow(row);
            }
            validateTableRows();
        });

        JButton loadExampleButton = new JButton("Load Example");
        loadExampleButton.addActionListener(event -> loadExampleData());

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controls.add(addRowButton);
        controls.add(deleteRowButton);
        controls.add(loadExampleButton);

        add(controls, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(validationLabel, BorderLayout.SOUTH);

        tableModel.addTableModelListener(this::onTableChange);
        loadExampleData();
    }

    private void onTableChange(TableModelEvent event) {
        validateTableRows();
    }

    private void loadExampleData() {
        tableModel.setRowCount(0);
        tableModel.addRow(new Object[]{1, 0, 6, 2});
        tableModel.addRow(new Object[]{2, 1, 4, 1});
        tableModel.addRow(new Object[]{3, 2, 3, 3});
        tableModel.addRow(new Object[]{4, 3, 5, 2});
        validateTableRows();
    }

    private boolean validateTableRows() {
        for (int row = 0; row < tableModel.getRowCount(); row++) {
            Integer pid = parseCellAsInteger(row, 0);
            Integer arrival = parseCellAsInteger(row, 1);
            Integer burst = parseCellAsInteger(row, 2);
            Integer priority = parseCellAsInteger(row, 3);

            if (pid == null || arrival == null || burst == null || priority == null) {
                validationLabel.setText("Row " + (row + 1) + " must contain integers only.");
                return false;
            }
            if (pid < 0 || arrival < 0 || priority < 0 || burst <= 0) {
                validationLabel.setText("Row " + (row + 1) + " must be non-negative and burst > 0.");
                return false;
            }
        }

        validationLabel.setText(" ");
        return true;
    }

    private Integer parseCellAsInteger(int row, int column) {
        Object value = tableModel.getValueAt(row, column);
        if (value == null) {
            return null;
        }
        try {
            return Integer.parseInt(String.valueOf(value).trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    /**
     * Converts table rows into process DTO list.
     *
     * @return list of process DTOs
     */
    public List<ProcessDTO> toProcessList() {
        if (!validateTableRows()) {
            throw new IllegalArgumentException("Invalid process table rows.");
        }

        List<ProcessDTO> processes = new ArrayList<>();
        for (int row = 0; row < tableModel.getRowCount(); row++) {
            int pid = Integer.parseInt(String.valueOf(tableModel.getValueAt(row, 0)).trim());
            int arrival = Integer.parseInt(String.valueOf(tableModel.getValueAt(row, 1)).trim());
            int burst = Integer.parseInt(String.valueOf(tableModel.getValueAt(row, 2)).trim());
            int priority = Integer.parseInt(String.valueOf(tableModel.getValueAt(row, 3)).trim());
            processes.add(new ProcessDTO(pid, arrival, burst, priority));
        }
        return processes;
    }
}
