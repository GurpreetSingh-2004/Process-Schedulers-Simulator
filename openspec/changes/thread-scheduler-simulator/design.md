## Context

This change introduces a full-stack thread scheduling simulator composed of a Python backend and a Java Swing desktop client. The backend owns scheduling correctness, simulation state transitions, and metric computation. The desktop client owns operator input, visualization, and algorithm comparison UX. The architecture is constrained by a strict API boundary: Java communicates only with Flask over HTTP on `localhost:5000` using snake_case payload fields.

The implementation spans multiple modules and languages, includes custom policy execution concerns, and has correctness-sensitive algorithm behavior (preemption, queue demotion, contiguous timelines, and context switch accounting). These traits justify an upfront design before implementation.

## Goals / Non-Goals

**Goals:**
- Deliver deterministic and testable scheduler implementations (Round Robin, Priority preemptive/non-preemptive, MLFQ, custom policy).
- Provide a stable Flask API contract (`GET /algorithms`, `POST /simulate`) with robust validation and consistent error responses.
- Provide a Java 17 Swing UI that can submit workloads, animate Gantt execution, and display aggregate/per-process metrics.
- Support safe custom policy evaluation with a restricted execution namespace and explicit unsafe-token rejection.
- Ensure production-quality tests across unit, integration, and end-to-end flows.

**Non-Goals:**
- Distributed or remote execution beyond localhost.
- Persistent storage, user authentication, or multi-user collaboration.
- Kernel-level real process scheduling.
- Web frontend or non-Swing GUI alternatives.

## Decisions

1. **Canonical backend domain model in Python dataclasses**
   - Decision: Define `Process`, `GanttEntry`, and `SimulationResult` as typed dataclasses with computed properties and serializer methods.
   - Rationale: Minimizes boilerplate, improves testability, and keeps scheduling logic explicit.
   - Alternatives considered:
     - Plain dictionaries: rejected due to weak typing and fragile key usage.
     - ORM/entity framework: rejected as unnecessary for in-memory simulation.

2. **Tick-based simulation loops with explicit ready queues**
   - Decision: Use clock/tick simulation with deterministic queue operations and scheduler-specific preemption rules.
   - Rationale: Matches educational scheduler semantics and allows contiguous Gantt generation.
   - Alternatives considered:
     - Event-only simulation: rejected because fine-grained preemption and queue-level animation complexity increases.

3. **Separate metric aggregation from algorithm execution**
   - Decision: Keep algorithm modules focused on execution and process timing updates; compute aggregates via `Metrics` and `SimulationRunner`.
   - Rationale: Separates concerns and simplifies testing per unit.
   - Alternatives considered:
     - Inlined metrics inside each scheduler: rejected due to duplication and drift risk.

4. **Flask as thin orchestration/API layer**
   - Decision: `app.py` validates input, selects scheduler, runs simulation, returns standardized JSON.
   - Rationale: Keeps API logic compact and backend extensible.
   - Alternatives considered:
     - FastAPI: rejected to align with explicit story requirement.

5. **Strict snake_case contract shared by Python and Java DTOs**
   - Decision: Java DTO fields and JSON serialization use snake_case names to match Python exactly.
   - Rationale: Avoids mapping ambiguity and integration defects.
   - Alternatives considered:
     - CamelCase Java fields with custom adapters: rejected for avoidable complexity.

6. **Safe custom policy evaluation**
   - Decision: For custom algorithm requests, reject suspicious tokens (`import`, `open`, `exec`, `__`) before `eval`, then evaluate with namespace `{"__builtins__": {}, "min": min, "max": max, "sorted": sorted}`.
   - Rationale: Reduces attack surface while preserving simple expression-based policies.
   - Alternatives considered:
     - Unrestricted eval: rejected for security risk.
     - Separate DSL parser: deferred to keep scope aligned.

7. **Swing animation by incremental Gantt entry playback**
   - Decision: Use `javax.swing.Timer` to reveal one Gantt entry per tick with speed control.
   - Rationale: Predictable animation and simple pause/reset behavior.
   - Alternatives considered:
     - Full timeline render only: rejected because real-time playback is a requirement.

## Risks / Trade-offs

- **[Risk] Algorithm divergence across implementations** → **Mitigation**: Shared process model, consistent tests per algorithm, integration tests asserting contiguous gantt and non-null metrics.
- **[Risk] Custom policy misuse or malformed lambda** → **Mitigation**: Pre-eval token filter, restricted eval namespace, explicit HTTP 400 messages.
- **[Risk] Java/Python JSON mismatch** → **Mitigation**: Snake_case DTO contract, API integration tests, strict validation in Flask.
- **[Risk] Swing animation stutter on larger timelines** → **Mitigation**: Step-based rendering and adjustable timer interval (50–1000ms).
- **[Risk] Complexity in compare mode** → **Mitigation**: Reuse shared metrics/gantt DTO models and isolate comparison rendering in dedicated panel.

## Migration Plan

1. Add Python core modules and tests in story order; run pytest after each phase.
2. Add Flask API and validate request/response contract locally on `localhost:5000`.
3. Scaffold Java Maven project and client models; validate algorithm list and simulation call paths.
4. Build Swing panels and main frame wiring; verify end-to-end execution from Java to Python.
5. Enable custom policy editor and backend sandbox evaluation; add end-to-end guardrail tests.

Rollback strategy:
- If instability appears, disable API exposure of `custom` temporarily while keeping core algorithms available.
- Revert specific story modules while preserving prior passing test baselines.

## Open Questions

- Should idle CPU periods be rendered as explicit `pid = 0`/`IDLE` entries in the API response or omitted from chart input?
- Should context switch count include transitions to/from idle, or only process-to-process switches?
- For compare mode “winner”, should lower value always win or should per-metric direction be configurable in UI?
