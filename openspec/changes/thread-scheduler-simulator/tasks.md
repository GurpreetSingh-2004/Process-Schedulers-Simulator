## 1. Python Core Data Model

- [x] 1.1 Create `process.py` with `Process` dataclass, `ProcessState` enum, computed timing properties, and type hints.
- [x] 1.2 Add `tests/test_process.py` covering turnaround, waiting, and response happy/edge scenarios.
- [x] 1.3 Create `process_queue.py` with insert/peek/pop/get_arrived comparator behavior.
- [x] 1.4 Add `tests/test_process_queue.py` for arrival filtering and custom ordering semantics.

## 2. Python Scheduling Algorithms

- [x] 2.1 Implement `round_robin.py` with quantum rotation, mid-run arrivals, context-switch tracking, and gantt output.
- [x] 2.2 Add `tests/test_round_robin.py` for three-process and single-process edge case behavior.
- [x] 2.3 Implement `priority_scheduler.py` supporting both preemptive and non-preemptive execution paths.
- [x] 2.4 Add `tests/test_priority_scheduler.py` proving late higher-priority process preempts in preemptive mode.
- [x] 2.5 Implement `mlfq.py` with multi-level quanta, demotion policy, and queue-level gantt entries.
- [x] 2.6 Add `tests/test_mlfq.py` validating demotion after full-quantum usage.
- [x] 2.7 Implement `custom_scheduler.py` with pluggable policy function, signature checks, and built-in `fcfs_policy`/`sjf_policy`.
- [x] 2.8 Add `tests/test_custom_scheduler.py` using deterministic min-pid policy and error-path validation.

## 3. Simulation Engine and Metrics

- [x] 3.1 Implement `simulation_runner.py` with `SimulationResult` dataclass, aggregate averages, and `to_dict()` serialization.
- [x] 3.2 Add `tests/test_simulation_runner.py` integration run for Round Robin with five processes.
- [x] 3.3 Implement `metrics.py` with avg metrics, CPU utilization, throughput, and delta comparison support.
- [x] 3.4 Add `tests/test_metrics.py` using hand-calculated known values and compare assertions.

## 4. Flask API and Contract Validation

- [x] 4.1 Implement `app.py` with `GET /algorithms` and `POST /simulate` using strict request validation and consistent 400 error payloads.
- [x] 4.2 Add API tests in `tests/test_app.py` for valid requests, invalid payloads, and algorithm routing correctness.
- [x] 4.3 Add executable `__main__` entry to run Flask on `localhost:5000`.

## 5. Java Scaffold and API Client

- [x] 5.1 Create `pom.xml` (Java 17) with OkHttp and JSON dependencies plus compiler/runtime plugins.
- [x] 5.2 Create Java DTOs under `src/main/java/.../model/` (`ProcessDTO`, `GanttEntry`, `SimulationResult`, `Metrics`, `SimulationRequest`) using snake_case mappings.
- [x] 5.3 Implement `ApiClient.java` methods `fetchAlgorithms()` and `sendSimulationRequest()` with descriptive RuntimeException errors and dialog surfacing.

## 6. Java Swing Panels

- [x] 6.1 Implement `ProcessInputPanel.java` table editor, row controls, example loader, and inline validation.
- [x] 6.2 Implement `GanttChartPanel.java` custom painting, animation timer controls, and speed slider.
- [x] 6.3 Implement `MetricsDashboardPanel.java` per-process table, aggregate cards, compare mode view, and CSV export workflow.
- [x] 6.4 Implement `PolicyEditorPanel.java` with lambda hint text and non-empty validation logic.

## 7. Main Wiring and End-to-End Verification

- [x] 7.1 Implement `MainFrame.java` layout and panel wiring (algorithm selector, params, process input, gantt, metrics, collapsible policy editor).
- [x] 7.2 Wire Run Simulation action from Java UI to Flask API and bind returned results to gantt/metrics components.
- [x] 7.3 Extend `app.py` custom mode with restricted eval namespace and unsafe-token rejection (`import`, `open`, `exec`, `__`).
- [x] 7.4 Add end-to-end Python test covering five processes across all required algorithms with contiguity and non-null metric assertions.
- [x] 7.5 Run full Python test suite and Java build checks to validate implementation readiness.
