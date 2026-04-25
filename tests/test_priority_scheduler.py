from process import Process
from priority_scheduler import PriorityScheduler


def test_priority_non_preemptive_happy_path() -> None:
    processes = [
        Process(pid=1, arrival_time=0, burst_time=4, priority=3),
        Process(pid=2, arrival_time=0, burst_time=2, priority=1),
    ]

    scheduler = PriorityScheduler(processes=processes, preemptive=False)
    gantt = scheduler.run()

    assert gantt[0].pid == 2
    assert processes[1].finish_time == 2


def test_priority_preemptive_late_high_priority_arrival() -> None:
    processes = [
        Process(pid=1, arrival_time=0, burst_time=5, priority=3),
        Process(pid=2, arrival_time=2, burst_time=2, priority=1),
    ]

    scheduler = PriorityScheduler(processes=processes, preemptive=True)
    gantt = scheduler.run()

    timeline = [(entry.pid, entry.start, entry.end) for entry in gantt]
    assert timeline[0] == (1, 0, 2)
    assert timeline[1] == (2, 2, 4)
    assert timeline[2] == (1, 4, 7)