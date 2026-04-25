from process import Process
from round_robin import RoundRobin


def test_round_robin_three_processes() -> None:
    processes = [
        Process(pid=1, arrival_time=0, burst_time=5, priority=2),
        Process(pid=2, arrival_time=1, burst_time=3, priority=1),
        Process(pid=3, arrival_time=2, burst_time=2, priority=3),
    ]

    scheduler = RoundRobin(processes=processes, quantum=2)
    gantt = scheduler.run()

    assert len(gantt) > 0
    assert processes[0].finish_time is not None
    assert processes[1].finish_time is not None
    assert processes[2].finish_time is not None
    assert scheduler.context_switches > 0


def test_round_robin_single_process_edge_case() -> None:
    processes = [Process(pid=1, arrival_time=0, burst_time=4, priority=1)]
    scheduler = RoundRobin(processes=processes, quantum=2)

    gantt = scheduler.run()

    assert [(entry.pid, entry.start, entry.end) for entry in gantt] == [(1, 0, 2), (1, 2, 4)]
    assert processes[0].finish_time == 4
    assert scheduler.context_switches == 0