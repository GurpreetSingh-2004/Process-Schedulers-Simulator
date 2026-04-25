## ADDED Requirements

### Requirement: Algorithm discovery endpoint
The API SHALL expose `GET /algorithms` returning the supported algorithm identifiers as JSON.

#### Scenario: Fetch supported algorithms
- **WHEN** a client calls `GET /algorithms`
- **THEN** the API responds 200 with `{"algorithms": ["round_robin", "priority_preemptive", "priority_non_preemptive", "mlfq", "custom"]}`

### Requirement: Simulation execution endpoint
The API SHALL expose `POST /simulate` accepting `algorithm`, `processes`, and optional `params` fields in snake_case, then return the serialized simulation result.

#### Scenario: Valid simulation request
- **WHEN** the request body contains a valid algorithm, valid process records, and valid params
- **THEN** the API responds 200 with gantt, process metrics, context switches, and aggregate metrics fields

### Requirement: Validation and error format
The API SHALL reject invalid payloads with appropriate HTTP 400 responses and a JSON body containing only an `error` string describing the issue.

#### Scenario: Invalid process payload
- **WHEN** a process has missing required fields or non-numeric values
- **THEN** the API responds 400 with `{"error": "..."}` describing the validation failure
