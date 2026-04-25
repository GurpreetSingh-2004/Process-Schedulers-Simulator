from process import Process


def test_computed_time_properties_happy_path() -> None:
    process = Process(pid=1, arrival_time=2, burst_time=5, priority=1)
    process.start_time = 4
    process.finish_time = 10

    assert process.turnaround_time == 8
    assert process.waiting_time == 3
    assert process.response_time == 2


def test_computed_time_properties_edge_when_unset() -> None:
    process = Process(pid=2, arrival_time=0, burst_time=3, priority=2)

    assert process.turnaround_time is None
    assert process.waiting_time is None
    assert process.response_time is None