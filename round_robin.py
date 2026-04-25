from __future__ import annotations

from collections import deque
from dataclasses import dataclass

from process import Process, ProcessState


@dataclass
class GanttEntry:
    pid: int
    start: int
    end: int
    queue_level: int | None = None


class RoundRobin:
    def __init__(self, processes: list[Process], quantum: int) -> None:
        if quantum <= 0:
            raise ValueError("quantum must be > 0")
        self.processes = sorted(processes, key=lambda process: (process.arrival_time, process.pid))
        self.quantum = quantum
        self.context_switches = 0

    def run(self) -> list[GanttEntry]:
        try:
            gantt: list[GanttEntry] = []
            ready: deque[Process] = deque()
            total = len(self.processes)
            completed = 0
            index = 0
            clock = 0
            previous_pid: int | None = None

            while completed < total:
                while index < total and self.processes[index].arrival_time <= clock:
                    arriving = self.processes[index]
                    arriving.state = ProcessState.READY
                    ready.append(arriving)
                    index += 1

                if not ready:
                    if index < total:
                        clock = max(clock, self.processes[index].arrival_time)
                        continue
                    break

                current = ready.popleft()
                if current.start_time is None:
                    current.start_time = clock

                if previous_pid is not None and previous_pid != current.pid:
                    self.context_switches += 1

                current.state = ProcessState.RUNNING
                run_time = min(self.quantum, current.remaining_time)
                start = clock
                end = clock + run_time
                gantt.append(GanttEntry(pid=current.pid, start=start, end=end))

                clock = end
                current.remaining_time -= run_time

                while index < total and self.processes[index].arrival_time <= clock:
                    arriving = self.processes[index]
                    arriving.state = ProcessState.READY
                    ready.append(arriving)
                    index += 1

                if current.remaining_time == 0:
                    current.state = ProcessState.DONE
                    current.finish_time = clock
                    completed += 1
                else:
                    current.state = ProcessState.READY
                    ready.append(current)

                previous_pid = current.pid

            return gantt
        except Exception as exc:
            raise RuntimeError(f"RoundRobin run failed: {exc}") from exc