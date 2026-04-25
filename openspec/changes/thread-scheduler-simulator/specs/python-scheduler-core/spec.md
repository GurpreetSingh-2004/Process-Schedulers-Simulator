## ADDED Requirements

### Requirement: Canonical process lifecycle model
The system SHALL model every simulated process with immutable identity fields (`pid`, `arrival_time`, `burst_time`, `priority`) and mutable execution fields (`remaining_time`, `state`, `start_time`, `finish_time`) supporting states READY, RUNNING, WAITING, and DONE.

#### Scenario: Process starts and completes
- **WHEN** a process is admitted and scheduled until completion
- **THEN** the process transitions through valid states and ends in DONE with `remaining_time = 0`

### Requirement: Deterministic queue operations
The system SHALL provide queue operations to insert, inspect by comparator without removal, pop by comparator with removal, and list all arrived processes at a given clock tick.

#### Scenario: Comparator-based pop
- **WHEN** two or more ready processes exist and a comparator is provided
- **THEN** the selected process is the comparator-minimum and is removed from the queue

### Requirement: Scheduler algorithm support
The system SHALL implement Round Robin, Priority (preemptive and non-preemptive), MLFQ, and custom-policy scheduling using a shared process model.

#### Scenario: Round Robin timeslice rotation
- **WHEN** multiple READY processes are present in Round Robin with a finite quantum
- **THEN** execution rotates by quantum while preserving arrival-time admission and completion metrics

### Requirement: Simulation result contract
The system SHALL return simulation results containing a contiguous gantt timeline, per-process computed metrics, and context switch count.

#### Scenario: Simulation returns non-empty gantt
- **WHEN** at least one process has positive burst time
- **THEN** the simulation result contains at least one gantt entry and per-process metrics are populated
