## ADDED Requirements

### Requirement: Story-level Python test coverage
The project SHALL include pytest files in `tests/` for each Python story module with at least one happy-path and one edge-case test.

#### Scenario: Property metric tests
- **WHEN** process start and finish times are populated
- **THEN** tests assert exact waiting, turnaround, and response computations

### Requirement: Integration simulation validation
The project SHALL include integration tests that execute real scheduler runs and verify non-empty gantt output and populated metrics.

#### Scenario: Round Robin integration run
- **WHEN** five valid processes are simulated using Round Robin
- **THEN** gantt output is non-empty and aggregate metrics are present

### Requirement: End-to-end contiguous timeline checks
The project SHALL include API-level end-to-end tests for multiple algorithms ensuring gantt entries are contiguous without time gaps.

#### Scenario: Multi-algorithm contiguity
- **WHEN** identical process inputs are simulated for all required algorithms
- **THEN** each returned gantt timeline has adjacent entries where `next.start == current.end`
