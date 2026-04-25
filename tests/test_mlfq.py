from process import Process
from mlfq import MLFQ


def test_mlfq_happy_path_generates_queue_levels() -> None:
    processes = [
        Process(pid=1, arrival_time=0, burst_time=3, priority=1),
        Process(pid=2, arrival_time=1, burst_time=2, priority=2),
    ]
    scheduler = MLFQ(processes=processes, levels=[2, 4])

    gantt = scheduler.run()

    assert len(gantt) > 0
    assert all(entry.queue_level is not None for entry in gantt)


def test_mlfq_demotes_after_full_quantum() -> None:
    processes = [Process(pid=1, arrival_time=0, burst_time=6, priority=1)]
    scheduler = MLFQ(processes=processes, levels=[2, 4])

    gantt = scheduler.run()

    assert gantt[0].queue_level == 0
    assert gantt[0].start == 0
    assert gantt[0].end == 2
    assert any(entry.queue_level == 1 for entry in gantt[1:])