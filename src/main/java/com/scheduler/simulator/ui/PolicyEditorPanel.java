package com.scheduler.simulator.ui;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Color;

public class PolicyEditorPanel extends JPanel {
    private final JTextArea policyTextArea;
    private final JLabel validationLabel;

    public PolicyEditorPanel() {
        super(new BorderLayout(6, 6));
        setBorder(BorderFactory.createTitledBorder("Custom Policy"));

        JLabel hintLabel = new JLabel("lambda ready_list, clock: <expression returning a process>");
        hintLabel.setForeground(new Color(60, 60, 60));

        policyTextArea = new JTextArea(8, 24);
        policyTextArea.setText("lambda ready_list, clock: min(ready_list, key=lambda p: p.pid)");

        validationLabel = new JLabel(" ");
        validationLabel.setForeground(Color.RED);

        add(hintLabel, BorderLayout.NORTH);
        add(new JScrollPane(policyTextArea), BorderLayout.CENTER);
        add(validationLabel, BorderLayout.SOUTH);
    }

    public String getPolicyCode() {
        return policyTextArea.getText();
    }

    public boolean validateNonEmpty() {
        if (policyTextArea.getText() == null || policyTextArea.getText().trim().isEmpty()) {
            validationLabel.setText("Policy code is required for custom algorithm.");
            return false;
        }
        validationLabel.setText(" ");
        return true;
    }
}
