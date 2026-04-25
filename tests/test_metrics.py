from process import Process
from metrics import Metrics


def test_metrics_with_known_values() -> None:
    p1 = Process(pid=1, arrival_time=0, burst_time=5, priority=1)
    p1.start_time = 0
    p1.finish_time = 5
    p2 = Process(pid=2, arrival_time=1, burst_time=3, priority=2)
    p2.start_time = 5
    p2.finish_time = 8

    metrics = Metrics(processes=[p1, p2], total_time=8)

    assert metrics.avg_turnaround == 6.0
    assert metrics.avg_waiting == 2.0
    assert metrics.avg_response == 2.0
    assert metrics.cpu_utilisation == 100.0
    assert metrics.throughput == 0.25


def test_metrics_compare_deltas() -> None:
    a = Process(pid=1, arrival_time=0, burst_time=4, priority=1)
    a.start_time = 0
    a.finish_time = 4
    b = Process(pid=2, arrival_time=0, burst_time=2, priority=1)
    b.start_time = 4
    b.finish_time = 6

    c = Process(pid=3, arrival_time=0, burst_time=3, priority=1)
    c.start_time = 0
    c.finish_time = 3
    d = Process(pid=4, arrival_time=0, burst_time=3, priority=1)
    d.start_time = 3
    d.finish_time = 6

    m1 = Metrics(processes=[a, b], total_time=6)
    m2 = Metrics(processes=[c, d], total_time=6)

    deltas = m1.compare(m2)

    assert "avg_waiting_delta" in deltas
    assert "throughput_delta" in deltas