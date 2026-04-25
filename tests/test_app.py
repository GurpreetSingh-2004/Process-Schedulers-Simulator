from app import app


def test_algorithms_endpoint() -> None:
    client = app.test_client()
    response = client.get("/algorithms")

    assert response.status_code == 200
    payload = response.get_json()
    assert "round_robin" in payload["algorithms"]


def test_simulate_valid_round_robin_request() -> None:
    client = app.test_client()
    response = client.post(
        "/simulate",
        json={
            "algorithm": "round_robin",
            "processes": [
                {"pid": 1, "arrival_time": 0, "burst_time": 4, "priority": 1},
                {"pid": 2, "arrival_time": 1, "burst_time": 2, "priority": 2},
            ],
            "params": {"quantum": 2},
        },
    )

    assert response.status_code == 200
    payload = response.get_json()
    assert "gantt" in payload
    assert "avg_waiting_time" in payload


def test_simulate_invalid_payload_returns_400() -> None:
    client = app.test_client()
    response = client.post(
        "/simulate",
        json={
            "algorithm": "round_robin",
            "processes": [{"pid": 1, "arrival_time": 0, "priority": 1}],
            "params": {"quantum": 2},
        },
    )

    assert response.status_code == 400
    payload = response.get_json()
    assert "error" in payload


def test_custom_policy_unsafe_token_rejected() -> None:
    client = app.test_client()
    response = client.post(
        "/simulate",
        json={
            "algorithm": "custom",
            "processes": [{"pid": 1, "arrival_time": 0, "burst_time": 3, "priority": 1}],
            "params": {"quantum": 1, "policy_code": "lambda ready_list, clock: __import__('os')"},
        },
    )

    assert response.status_code == 400
    payload = response.get_json()
    assert "error" in payload