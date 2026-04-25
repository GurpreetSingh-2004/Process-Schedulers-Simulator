package com.scheduler.simulator.ui;

import com.scheduler.simulator.model.GanttEntry;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GanttChartPanel extends JPanel {
    private final DrawCanvas canvas;
    private final JButton playButton;
    private final JButton pauseButton;
    private final JButton resetButton;
    private final JSlider speedSlider;
    private final JLabel speedLabel;

    private final Timer animationTimer;
    private List<GanttEntry> allEntries;
    private int shownEntries;

    public GanttChartPanel() {
        super(new BorderLayout(8, 8));

        this.allEntries = new ArrayList<>();
        this.shownEntries = 0;

        canvas = new DrawCanvas();
        add(canvas, BorderLayout.CENTER);

        playButton = new JButton("Play");
        pauseButton = new JButton("Pause");
        resetButton = new JButton("Reset");

        speedSlider = new JSlider(SwingConstants.HORIZONTAL, 50, 1000, 200);
        speedLabel = new JLabel("Speed: 200 ms/step");

        animationTimer = new Timer(200, event -> {
            Timer timer = (Timer) event.getSource();
            if (shownEntries < allEntries.size()) {
                shownEntries++;
                canvas.repaint();
            } else {
                timer.stop();
            }
        });

        playButton.addActionListener(event -> animationTimer.start());
        pauseButton.addActionListener(event -> animationTimer.stop());
        resetButton.addActionListener(event -> {
            animationTimer.stop();
            shownEntries = 0;
            canvas.repaint();
        });

        speedSlider.addChangeListener(event -> {
            int value = speedSlider.getValue();
            animationTimer.setDelay(value);
            speedLabel.setText("Speed: " + value + " ms/step");
        });

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controls.add(playButton);
        controls.add(pauseButton);
        controls.add(resetButton);
        controls.add(speedLabel);
        controls.add(speedSlider);

        add(controls, BorderLayout.SOUTH);
    }

    public void setEntries(List<GanttEntry> entries) {
        this.allEntries = entries == null ? new ArrayList<>() : new ArrayList<>(entries);
        this.shownEntries = 0;
        canvas.repaint();
    }

    private class DrawCanvas extends JPanel {
        private final Map<Integer, Color> colorMap = new HashMap<>();

        DrawCanvas() {
            setPreferredSize(new Dimension(900, 280));
            setBackground(Color.WHITE);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setStroke(new BasicStroke(1.5f));

            List<GanttEntry> visible = allEntries.subList(0, Math.min(shownEntries, allEntries.size()));
            if (visible.isEmpty()) {
                g2.setColor(Color.GRAY);
                g2.drawString("Run a simulation to display Gantt chart", 20, 30);
                g2.dispose();
                return;
            }

            int leftPadding = 70;
            int topPadding = 30;
            int rowHeight = 36;
            int barHeight = 24;
            int unitWidth = 24;

            Map<Integer, Integer> rowMap = new HashMap<>();
            int rowIndex = 0;
            for (GanttEntry entry : visible) {
                if (!rowMap.containsKey(entry.getPid())) {
                    rowMap.put(entry.getPid(), rowIndex++);
                }
            }

            for (GanttEntry entry : visible) {
                int pid = entry.getPid();
                int row = rowMap.get(pid);
                int x = leftPadding + entry.getStart() * unitWidth;
                int y = topPadding + row * rowHeight;
                int width = Math.max(1, (entry.getEnd() - entry.getStart()) * unitWidth);

                Color color = colorMap.computeIfAbsent(pid, key -> new Color((key * 53) % 255, (key * 97) % 255, (key * 151) % 255));
                g2.setColor(color);
                g2.fillRoundRect(x, y, width, barHeight, 8, 8);
                g2.setColor(Color.BLACK);
                g2.drawRoundRect(x, y, width, barHeight, 8, 8);
                g2.drawString("P" + pid, x + 6, y + 16);
            }

            g2.setColor(Color.BLACK);
            for (Map.Entry<Integer, Integer> rowEntry : rowMap.entrySet()) {
                int y = topPadding + rowEntry.getValue() * rowHeight + 16;
                g2.drawString("PID " + rowEntry.getKey(), 10, y);
            }

            int maxEnd = visible.get(visible.size() - 1).getEnd();
            int axisY = topPadding + rowMap.size() * rowHeight + 10;
            g2.drawLine(leftPadding, axisY, leftPadding + maxEnd * unitWidth, axisY);
            for (int tick = 0; tick <= maxEnd; tick++) {
                int x = leftPadding + tick * unitWidth;
                g2.drawLine(x, axisY, x, axisY + 4);
                g2.drawString(String.valueOf(tick), x - 4, axisY + 18);
            }
            g2.dispose();
        }
    }
}
