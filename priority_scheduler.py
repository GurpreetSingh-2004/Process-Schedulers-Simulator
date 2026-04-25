from __future__ import annotations

from process import Process, ProcessState
from round_robin import GanttEntry


class PriorityScheduler:
    def __init__(self, processes: list[Process], preemptive: bool = True) -> None:
        self.processes = sorted(processes, key=lambda process: (process.arrival_time, process.pid))
        self.preemptive = preemptive
        self.context_switches = 0

    def _select_next(self, ready: list[Process]) -> Process:
        return min(ready, key=lambda process: (process.priority, process.arrival_time, process.pid))

    @staticmethod
    def _append_gantt(gantt: list[GanttEntry], pid: int, start: int, end: int) -> None:
        if gantt and gantt[-1].pid == pid and gantt[-1].end == start:
            gantt[-1].end = end
        else:
            gantt.append(GanttEntry(pid=pid, start=start, end=end))

    def run(self) -> list[GanttEntry]:
        try:
            gantt: list[GanttEntry] = []
            ready: list[Process] = []
            total = len(self.processes)
            completed = 0
            index = 0
            clock = 0
            running: Process | None = None
            previous_pid: int | None = None

            while completed < total:
                while index < total and self.processes[index].arrival_time <= clock:
                    arriving = self.processes[index]
                    arriving.state = ProcessState.READY
                    ready.append(arriving)
                    index += 1

                if running and self.preemptive and ready:
                    candidate = self._select_next(ready)
                    if candidate.priority < running.priority:
                        running.state = ProcessState.READY
                        ready.append(running)
                        running = None

                if running is None:
                    if ready:
                        running = self._select_next(ready)
                        ready.remove(running)
                        if running.start_time is None:
                            running.start_time = clock
                        if previous_pid is not None and previous_pid != running.pid:
                            self.context_switches += 1
                    elif index < total:
                        clock = self.processes[index].arrival_time
                        continue
                    else:
                        break

                running.state = ProcessState.RUNNING
                start = clock
                clock += 1
                running.remaining_time -= 1
                self._append_gantt(gantt=gantt, pid=running.pid, start=start, end=clock)

                if running.remaining_time == 0:
                    running.state = ProcessState.DONE
                    running.finish_time = clock
                    previous_pid = running.pid
                    running = None
                    completed += 1
                else:
                    previous_pid = running.pid
                    if not self.preemptive:
                        continue

            return gantt
        except Exception as exc:
            raise RuntimeError(f"PriorityScheduler run failed: {exc}") from exc