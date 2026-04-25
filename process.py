from __future__ import annotations

from dataclasses import dataclass
from enum import Enum


class ProcessState(Enum):
    READY = "READY"
    RUNNING = "RUNNING"
    WAITING = "WAITING"
    DONE = "DONE"


@dataclass
class Process:
    pid: int
    arrival_time: int
    burst_time: int
    priority: int
    remaining_time: int | None = None
    state: ProcessState = ProcessState.READY
    start_time: int | None = None
    finish_time: int | None = None

    def __post_init__(self) -> None:
        if self.remaining_time is None:
            self.remaining_time = self.burst_time

    @property
    def turnaround_time(self) -> int | None:
        if self.finish_time is None:
            return None
        return self.finish_time - self.arrival_time

    @property
    def waiting_time(self) -> int | None:
        turnaround_time = self.turnaround_time
        if turnaround_time is None:
            return None
        return turnaround_time - self.burst_time

    @property
    def response_time(self) -> int | None:
        if self.start_time is None:
            return None
        return self.start_time - self.arrival_time