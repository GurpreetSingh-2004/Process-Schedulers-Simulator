## ADDED Requirements

### Requirement: Process table input workflow
The desktop UI SHALL provide a process-input table with columns PID, Arrival, Burst, and Priority plus row add/delete and example-load actions.

#### Scenario: Invalid row feedback
- **WHEN** any row contains negative integers or `burst_time <= 0`
- **THEN** the UI displays a red validation message and blocks simulation submission

### Requirement: Real-time gantt playback
The desktop UI SHALL render gantt entries as colored bars by PID with a time axis and animate one entry at a time with play, pause, reset, and speed controls.

#### Scenario: Animated playback progression
- **WHEN** the user presses Play after loading simulation results
- **THEN** the chart advances entry-by-entry at the selected timer interval

### Requirement: Metrics dashboard and comparison
The desktop UI SHALL display per-process metrics and aggregate cards, and SHALL support side-by-side compare mode across two algorithms with winner highlighting and CSV export.

#### Scenario: Compare mode export
- **WHEN** the user runs comparison mode and chooses Export
- **THEN** the UI writes a CSV file containing both algorithm metric outputs and comparison deltas

### Requirement: Main frame orchestration
The desktop UI SHALL provide a main frame that wires algorithm selection, parameter controls, process input, gantt panel, metrics dashboard, and conditional custom policy editor visibility.

#### Scenario: Custom policy visibility toggle
- **WHEN** algorithm selection changes to `custom`
- **THEN** the policy editor panel becomes visible; otherwise it remains hidden
