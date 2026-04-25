## Why

Teams need a deterministic way to study and compare core CPU scheduling algorithms with both programmatic and visual feedback. Building this now creates a production-ready simulator platform that supports algorithm experimentation, API-based automation, and an interactive desktop UI for teaching and performance analysis.

## What Changes

- Implement a Python scheduling engine from scratch with explicit process/thread models, ready queues, and simulation runners.
- Add production-grade implementations for Round Robin, Priority (preemptive and non-preemptive), Multi-Level Feedback Queue, and a custom policy scheduler.
- Expose simulation execution through a Flask REST API on `localhost:5000` with strict JSON validation and consistent error payloads.
- Add metrics computation and algorithm-comparison outputs (waiting, turnaround, response, CPU utilization, throughput, context-switch tracking).
- Build a Java 17 Swing desktop client that submits workloads to the Python API, animates Gantt charts in real time, and displays aggregate/per-process metrics.
- Add a policy editor workflow for safe custom scheduling expressions with restricted Python evaluation.
- Provide comprehensive Python test coverage from unit through integration and end-to-end API checks.

## Capabilities

### New Capabilities
- `python-scheduler-core`: Process model, queue abstraction, scheduler implementations, simulation runner, and metrics engine.
- `scheduler-rest-api`: Flask endpoints for listing algorithms and running validated simulations with structured error handling.
- `java-swing-simulator-ui`: Desktop UI for process input, simulation execution, animated Gantt visualization, metrics dashboard, and compare mode.
- `custom-policy-sandbox`: Safe custom policy execution path with restricted eval namespace and unsafe-token rejection.
- `algorithm-verification-tests`: Unit, integration, and end-to-end tests that validate scheduler correctness and API contract behavior.

### Modified Capabilities
- None.

## Impact

- Affected code: New Python modules (`process.py`, `process_queue.py`, `round_robin.py`, `priority_scheduler.py`, `mlfq.py`, `custom_scheduler.py`, `simulation_runner.py`, `metrics.py`, `app.py`) and new Java Maven project files (`pom.xml`, Swing panels, client, DTO models, main frame).
- APIs: Introduces `GET /algorithms` and `POST /simulate` REST contract with snake_case fields.
- Dependencies: Python runtime with Flask and pytest; Java 17 with Maven and OkHttp (plus JSON parser library in Maven scope).
- Systems: Localhost cross-process communication between Java UI and Python backend only; no direct language runtime coupling.
