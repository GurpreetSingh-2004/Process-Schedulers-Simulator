# Thread Scheduler Simulator

CPU/thread scheduling simulator with:

- Python Flask backend API
- Java 17 Swing desktop UI
- Multiple scheduling algorithms (Round Robin, Priority, MLFQ, Custom)

## Prerequisites

- Python 3.10+ (with `python` on PATH)
- Java 17+

## One-Command Run (Windows PowerShell)

From the project root:

```powershell
.\run_project.ps1
```

What this script does:

1. Creates `.venv` if missing
2. Installs Python dependencies from `requirements.txt`
3. Starts Flask backend on `http://127.0.0.1:5000`
4. Compiles and launches Java Swing UI via Maven wrapper
5. Stops the backend when the UI closes

## Manual Run (if needed)

### Terminal 1: Backend

```powershell
python -m venv .venv
.\.venv\Scripts\Activate.ps1
python -m pip install -r requirements.txt
python app.py
```

### Terminal 2: UI

```powershell
.\mvnw.cmd -q -DskipTests compile
.\mvnw.cmd exec:java
```

## Run Tests

```powershell
.\.venv\Scripts\python.exe -m pytest -q
```

## Key Files

- `app.py`: Flask API entry point
- `simulation_runner.py`: Core simulation runner
- `round_robin.py`: Round Robin scheduler
- `priority_scheduler.py`: Priority scheduling logic
- `mlfq.py`: Multi-Level Feedback Queue scheduler
- `custom_scheduler.py`: Custom scheduling policy support
- `src/main/java/com/scheduler/simulator/ui/MainFrame.java`: Swing app entry point

## API Endpoints

- `GET /algorithms`
- `POST /simulate`
