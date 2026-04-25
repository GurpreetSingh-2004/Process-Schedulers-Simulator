from __future__ import annotations

import inspect
from collections.abc import Callable

from process import Process, ProcessState
from round_robin import GanttEntry


PolicyFn = Callable[[list[Process], int], Process]


def fcfs_policy(ready_list: list[Process], clock: int) -> Process:
    del clock
    return min(ready_list, key=lambda process: (process.arrival_time, process.pid))


def sjf_policy(ready_list: list[Process], clock: int) -> Process:
    del clock
    return min(ready_list, key=lambda process: (process.burst_time, process.arrival_time, process.pid))


class CustomScheduler:
    def __init__(self, processes: list[Process], policy_fn: PolicyFn, quantum: int) -> None:
        if quantum <= 0:
            raise ValueError("quantum must be > 0")
        self.processes = sorted(processes, key=lambda process: (process.arrival_time, process.pid))
        self.policy_fn = policy_fn
        self.quantum = quantum
        self.context_switches = 0
        self._validate_policy_fn()

    def _validate_policy_fn(self) -> None:
        if not callable(self.policy_fn):
            raise TypeError("policy_fn must be callable")
        signature = inspect.signature(self.policy_fn)
        if len(signature.parameters) != 2:
            raise TypeError("policy_fn must accept exactly two parameters: (ready_list, clock)")

    @staticmethod
    def _append_gantt(gantt: list[GanttEntry], pid: int, start: int, end: int) -> None:
        if gantt and gantt[-1].pid == pid and gantt[-1].end == start:
            gantt[-1].end = end
        else:
            gantt.append(GanttEntry(pid=pid, start=start, end=end))

    def run(self) -> list[GanttEntry] | str:
        try:
            gantt: list[GanttEntry] = []
            ready: list[Process] = []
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
                        clock = self.processes[index].arrival_time
                        continue
                    break

                try:
                    selected = self.policy_fn(ready, clock)
                except Exception as exc:
                    return f"policy execution failed: {exc}"

                if selected not in ready:
                    return "policy execution failed: selected process is not in ready_list"

                ready.remove(selected)
                if selected.start_time is None:
                    selected.start_time = clock
                if previous_pid is not None and previous_pid != selected.pid:
                    self.context_switches += 1

                selected.state = ProcessState.RUNNING
                run_time = min(self.quantum, selected.remaining_time)
                start = clock
                clock += run_time
                selected.remaining_time -= run_time
                self._append_gantt(gantt=gantt, pid=selected.pid, start=start, end=clock)

                while index < total and self.processes[index].arrival_time <= clock:
                    arriving = self.processes[index]
                    arriving.state = ProcessState.READY
                    ready.append(arriving)
                    index += 1

                if selected.remaining_time == 0:
                    selected.state = ProcessState.DONE
                    selected.finish_time = clock
                    completed += 1
                else:
                    selected.state = ProcessState.READY
                    ready.append(selected)

                previous_pid = selected.pid

            return gantt
        except Exception as exc:
            raise RuntimeError(f"CustomScheduler run failed: {exc}") from exc