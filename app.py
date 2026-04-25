from __future__ import annotations

from flask import Flask, jsonify, request

from custom_scheduler import CustomScheduler, fcfs_policy
from metrics import Metrics
from mlfq import MLFQ
from priority_scheduler import PriorityScheduler
from process import Process
from round_robin import RoundRobin
from simulation_runner import SimulationRunner

app = Flask(__name__)

ALGORITHMS = [
    "round_robin",
    "priority_preemptive",
    "priority_non_preemptive",
    "mlfq",
    "custom",
]


def _to_int(value, field_name: str) -> int:
    try:
        return int(value)
    except (TypeError, ValueError) as exc:
        raise ValueError(f"invalid integer for {field_name}") from exc


def _parse_processes(raw_processes: list[dict]) -> list[Process]:
    parsed: list[Process] = []
    for index, item in enumerate(raw_processes):
        if not isinstance(item, dict):
            raise ValueError(f"process at index {index} must be an object")

        required = ["pid", "arrival_time", "burst_time", "priority"]
        missing = [field for field in required if field not in item]
        if missing:
            raise ValueError(f"process at index {index} missing fields: {', '.join(missing)}")

        pid = _to_int(item["pid"], "pid")
        arrival_time = _to_int(item["arrival_time"], "arrival_time")
        burst_time = _to_int(item["burst_time"], "burst_time")
        priority = _to_int(item["priority"], "priority")

        if pid < 0 or arrival_time < 0 or priority < 0:
            raise ValueError("pid, arrival_time and priority must be non-negative")
        if burst_time <= 0:
            raise ValueError("burst_time must be > 0")

        parsed.append(
            Process(
                pid=pid,
                arrival_time=arrival_time,
                burst_time=burst_time,
                priority=priority,
            )
        )
    return parsed


def _build_scheduler(algorithm: str, processes: list[Process], params: dict):
    if algorithm == "round_robin":
        quantum = _to_int(params.get("quantum", 2), "quantum")
        return RoundRobin(processes=processes, quantum=quantum)

    if algorithm == "priority_preemptive":
        preemptive = bool(params.get("preemptive", True))
        return PriorityScheduler(processes=processes, preemptive=preemptive)

    if algorithm == "priority_non_preemptive":
        preemptive = bool(params.get("preemptive", False))
        return PriorityScheduler(processes=processes, preemptive=preemptive)

    if algorithm == "mlfq":
        levels = params.get("levels")
        if not isinstance(levels, list) or not levels:
            raise ValueError("levels must be a non-empty list of integers")
        parsed_levels = [_to_int(level, "levels") for level in levels]
        return MLFQ(processes=processes, levels=parsed_levels)

    if algorithm == "custom":
        policy_code = params.get("policy_code", "")
        quantum = _to_int(params.get("quantum", 1), "quantum")
        if not isinstance(policy_code, str) or not policy_code.strip():
            raise ValueError("policy_code is required for custom algorithm")

        lowered = policy_code.lower()
        for forbidden in ["import", "open", "exec", "__"]:
            if forbidden in lowered:
                raise ValueError(f"unsafe policy_code token detected: {forbidden}")

        restricted_namespace = {
            "__builtins__": {},
            "min": min,
            "max": max,
            "sorted": sorted,
        }

        try:
            evaluated = eval(policy_code, restricted_namespace, {})
            if not callable(evaluated):
                raise ValueError("policy_code did not evaluate to a callable")
        except Exception as exc:
            raise ValueError(f"policy eval failed: {exc}") from exc

        return CustomScheduler(processes=processes, policy_fn=evaluated, quantum=quantum)

    raise ValueError(f"unsupported algorithm: {algorithm}")


@app.get("/algorithms")
def algorithms():
    return jsonify({"algorithms": ALGORITHMS})


@app.post("/simulate")
def simulate():
    try:
        payload = request.get_json(silent=True)
        if not isinstance(payload, dict):
            raise ValueError("request body must be a JSON object")

        algorithm = payload.get("algorithm")
        if algorithm not in ALGORITHMS:
            raise ValueError("algorithm must be one of: " + ", ".join(ALGORITHMS))

        processes_payload = payload.get("processes")
        if not isinstance(processes_payload, list) or not processes_payload:
            raise ValueError("processes must be a non-empty list")
        processes = _parse_processes(processes_payload)

        params = payload.get("params", {})
        if not isinstance(params, dict):
            raise ValueError("params must be an object")

        scheduler = _build_scheduler(algorithm=algorithm, processes=processes, params=params)
        result = SimulationRunner(scheduler=scheduler).run()
        result_dict = result.to_dict()

        total_time = result.gantt[-1].end if result.gantt else 0
        computed_metrics = Metrics(processes=result.processes, total_time=total_time)
        result_dict["cpu_utilisation"] = computed_metrics.cpu_utilisation
        result_dict["throughput"] = computed_metrics.throughput

        return jsonify(result_dict), 200
    except ValueError as exc:
        return jsonify({"error": str(exc)}), 400
    except Exception as exc:
        return jsonify({"error": f"simulation failed: {exc}"}), 400


if __name__ == "__main__":
    app.run(host="127.0.0.1", port=5000)