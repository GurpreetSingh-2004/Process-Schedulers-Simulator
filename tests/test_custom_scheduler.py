from process import Process
from custom_scheduler import CustomScheduler


def test_custom_scheduler_deterministic_min_pid_policy() -> None:
    processes = [
        Process(pid=3, arrival_time=0, burst_time=2, priority=1),
        Process(pid=1, arrival_time=0, burst_time=2, priority=1),
    ]
    policy = lambda ready_list, clock: min(ready_list, key=lambda process: process.pid)
    scheduler = CustomScheduler(processes=processes, policy_fn=policy, quantum=1)

    gantt = scheduler.run()

    assert isinstance(gantt, list)
    assert gantt[0].pid == 1


def test_custom_scheduler_returns_error_string_on_policy_exception() -> None:
    processes = [Process(pid=1, arrival_time=0, burst_time=2, priority=1)]

    def failing_policy(ready_list, clock):
        raise ValueError("boom")

    scheduler = CustomScheduler(processes=processes, policy_fn=failing_policy, quantum=1)
    result = scheduler.run()

    assert isinstance(result, str)
    assert result.startswith("policy execution failed:")