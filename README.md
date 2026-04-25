# Thread Scheduler Simulator

This project is a CPU/thread scheduling simulator with:

- A Python backend simulation engine exposed through a Flask REST API
- A Java 17 Swing desktop GUI
- Multiple scheduling algorithms for comparing execution behavior and metrics

## Project Structure

- `app.py`: Flask API entry point
- `round_robin.py`: Round Robin scheduler
- `priority_scheduler.py`: Priority scheduling logic
- `mlfq.py`: Multi-Level Feedback Queue scheduler
- `custom_scheduler.py`: Custom scheduling policy support
- `simulation_runner.py`: Runs a scheduler and produces the result
- `metrics.py`: Computes simulation metrics
- `src/main/java/com/scheduler/simulator/ui/`: Java Swing UI
- `src/main/java/com/scheduler/simulator/client/ApiClient.java`: Java HTTP client for backend calls
- `tests/`: Python test suite

## Architecture

The application has two parts:

1. Java Swing frontend
2. Python Flask backend

The Swing UI collects process input and algorithm parameters, then sends them to the Flask API. The backend runs the selected scheduling algorithm and returns the simulation result, including Gantt chart data and performance metrics.

## Database and Data Storage

This project does **not** use a database.

There is no SQLite, MySQL, PostgreSQL, MongoDB, Redis, SQLAlchemy, or other database configuration in the codebase.

### Where data is stored

- Simulation input is entered in the Java UI and kept in memory while the app is running.
- The backend processes requests in memory and returns results immediately.
- Simulation results are displayed in the UI and are not persisted by default.

### What is written to disk

The only explicit data export in the project is a CSV export from the metrics comparison screen:

- The user can export algorithm comparison results to a file such as `comparison.csv`.
- This is handled in the Java UI using `FileWriter`.

So, by default, the app is an in-memory simulator with optional CSV export.

## Supported Algorithms

The backend currently supports:

- `round_robin`
- `priority_preemptive`
- `priority_non_preemptive`
- `mlfq`
- `custom`

## API Endpoints

The Flask backend runs locally at:

`http://127.0.0.1:5000`

### `GET /algorithms`

Returns the list of supported scheduling algorithms.

Example response:

```json
{
  "algorithms": [
    "round_robin",
    "priority_preemptive",
    "priority_non_preemptive",
    "mlfq",
    "custom"
  ]
}
```

Purpose:

- Lets the Java client populate the available algorithm options
- Confirms which algorithms the backend currently supports

### `POST /simulate`

Runs a scheduling simulation for the provided request payload.

Example request:

```json
{
  "algorithm": "round_robin",
  "processes": [
    { "pid": 1, "arrival_time": 0, "burst_time": 5, "priority": 2 },
    { "pid": 2, "arrival_time": 1, "burst_time": 3, "priority": 1 }
  ],
  "params": {
    "quantum": 2,
    "preemptive": true,
    "levels": [4, 8, 16]
  }
}
```

Example response:

```json
{
  "gantt": [],
  "processes": [],
  "avg_waiting_time": 0.0,
  "avg_turnaround_time": 0.0,
  "context_switches": 0,
  "cpu_utilisation": 0.0,
  "throughput": 0.0
}
```

Purpose:

- Validates the request payload
- Builds the requested scheduler
- Runs the simulation
- Returns per-process and aggregate scheduling metrics

## Custom Policy Support

The `custom` algorithm allows sending custom policy code through `params.policy_code`.

For safety, the backend rejects policy code containing:

- `import`
- `open`
- `exec`
- `__`

The evaluation environment is restricted to:

- `min`
- `max`
- `sorted`

## Python Setup

```powershell
cd C:\Users\Gurpreet\Desktop\Scheduler
python -m pip install -r requirements.txt
python -m pytest -q
python app.py
```

## Java Setup

```powershell
cd C:\Users\Gurpreet\Desktop\Scheduler
mvn -q -DskipTests compile
mvn exec:java
```

## Dependencies

### Python

- `Flask`
- `pytest`

### Java

- `okhttp`
- `jackson-databind`
- `jackson-annotations`

## Summary

- Frontend: Java Swing
- Backend: Python Flask
- Database: None
- Storage: In-memory, with optional CSV export
- APIs:
  - `GET /algorithms`
  - `POST /simulate`
