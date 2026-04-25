from app import app


def _assert_contiguous(gantt: list[dict]) -> None:
    for index in range(len(gantt) - 1):
        current = gantt[index]
        next_entry = gantt[index + 1]
        assert next_entry["start"] == current["end"]


def test_end_to_end_algorithms_contiguous_and_metrics_present() -> None:
    client = app.test_client()
    processes = [
        {"pid": 1, "arrival_time": 0, "burst_time": 7, "priority": 2},
        {"pid": 2, "arrival_time": 1, "burst_time": 4, "priority": 1},
        {"pid": 3, "arrival_time": 2, "burst_time": 5, "priority": 3},
        {"pid": 4, "arrival_time": 3, "burst_time": 2, "priority": 2},
        {"pid": 5, "arrival_time": 4, "burst_time": 3, "priority": 1},
    ]

    algorithm_requests = [
        ("round_robin", {"quantum": 2}),
        ("priority_preemptive", {"preemptive": True}),
        ("priority_non_preemptive", {"preemptive": False}),
        ("mlfq", {"levels": [2, 4, 8]}),
        ("custom", {"quantum": 1, "policy_code": "lambda ready_list, clock: min(ready_list, key=lambda p: p.pid)"}),
    ]

    for algorithm, params in algorithm_requests:
        response = client.post(
            "/simulate",
            json={"algorithm": algorithm, "processes": processes, "params": params},
        )
        assert response.status_code == 200

        payload = response.get_json()
        assert payload["avg_waiting_time"] is not None
        assert payload["avg_turnaround_time"] is not None
        assert payload["avg_response_time"] is not None
        assert payload["gantt"]

        _assert_contiguous(payload["gantt"])