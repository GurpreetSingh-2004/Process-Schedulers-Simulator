from __future__ import annotations

from dataclasses import dataclass

from process import Process
from round_robin import GanttEntry


@dataclass
class SimulationResult:
    gantt: list[GanttEntry]
    processes: list[Process]
    context_switches: int
    avg_waiting_time: float
    avg_turnaround_time: float
    avg_response_time: float

    def to_dict(self) -> dict:
        return {
            "gantt": [
                {
                    "pid": entry.pid,
                    "start": entry.start,
                    "end": entry.end,
                    "queue_level": entry.queue_level,
                }
                for entry in self.gantt
            ],
            "processes": [
                {
                    "pid": process.pid,
                    "arrival_time": process.arrival_time,
                    "burst_time": process.burst_time,
                    "priority": process.priority,
                    "remaining_time": process.remaining_time,
                    "state": process.state.value,
                    "start_time": process.start_time,
                    "finish_time": process.finish_time,
                    "turnaround_time": process.turnaround_time,
                    "waiting_time": process.waiting_time,
                    "response_time": process.response_time,
                }
                for process in self.processes
            ],
            "context_switches": self.context_switches,
            "avg_waiting_time": self.avg_waiting_time,
            "avg_turnaround_time": self.avg_turnaround_time,
            "avg_response_time": self.avg_response_time,
        }


class SimulationRunner:
    def __init__(self, scheduler) -> None:
        self.scheduler = scheduler

    def run(self) -> SimulationResult:
        try:
            gantt = self.scheduler.run()
            if isinstance(gantt, str):
                raise ValueError(gantt)

            processes: list[Process] = self.scheduler.processes
            waiting_values = [process.waiting_time for process in processes if process.waiting_time is not None]
            turnaround_values = [
                process.turnaround_time for process in processes if process.turnaround_time is not None
            ]
            response_values = [process.response_time for process in processes if process.response_time is not None]

            avg_waiting_time = sum(waiting_values) / len(waiting_values) if waiting_values else 0.0
            avg_turnaround_time = sum(turnaround_values) / len(turnaround_values) if turnaround_values else 0.0
            avg_response_time = sum(response_values) / len(response_values) if response_values else 0.0

            return SimulationResult(
                gantt=gantt,
                processes=processes,
                context_switches=getattr(self.scheduler, "context_switches", 0),
                avg_waiting_time=avg_waiting_time,
                avg_turnaround_time=avg_turnaround_time,
                avg_response_time=avg_response_time,
            )
        except Exception as exc:
            raise RuntimeError(f"SimulationRunner run failed: {exc}") from exc