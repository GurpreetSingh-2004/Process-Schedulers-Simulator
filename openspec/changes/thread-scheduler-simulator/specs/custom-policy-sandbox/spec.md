## ADDED Requirements

### Requirement: Restricted custom policy evaluation
The backend SHALL evaluate custom policy expressions only within namespace `{"__builtins__": {}, "min": min, "max": max, "sorted": sorted}`.

#### Scenario: Safe lambda evaluation
- **WHEN** a client submits a valid lambda expression using only permitted names
- **THEN** the expression is evaluated and used as the scheduling policy function

### Requirement: Unsafe token rejection
The backend SHALL reject any `policy_code` containing `import`, `open`, `exec`, or `__` before attempting evaluation.

#### Scenario: Rejected unsafe expression
- **WHEN** the submitted policy string includes an unsafe token
- **THEN** the API responds 400 with an error describing unsafe policy input

### Requirement: Policy-eval failure handling
The backend SHALL catch all evaluation/runtime exceptions for custom policy execution and return HTTP 400 with `{"error": "policy eval failed: ..."}`.

#### Scenario: Invalid lambda signature
- **WHEN** the submitted policy is not callable with `(ready_list, clock)`
- **THEN** the API responds 400 with a policy eval failure message
