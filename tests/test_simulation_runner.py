from process import Process
from round_robin import RoundRobin
from simulation_runner import SimulationRunner


def test_simulation_runner_round_robin_integration() -> None:
    processes = [
        Process(pid=1, arrival_time=0, burst_time=5, priority=2),
        Process(pid=2, arrival_time=1, burst_time=3, priority=1),
        Process(pid=3, arrival_time=2, burst_time=4, priority=3),
        Process(pid=4, arrival_time=3, burst_time=2, priority=2),
        Process(pid=5, arrival_time=4, burst_time=1, priority=1),
    ]
    scheduler = RoundRobin(processes=processes, quantum=2)
    runner = SimulationRunner(scheduler=scheduler)

    result = runner.run()

    assert len(result.gantt) > 0
    assert result.avg_waiting_time >= 0