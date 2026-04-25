from __future__ import annotations

from collections import deque

from process import Process, ProcessState
from round_robin import GanttEntry


class MLFQ:
    def __init__(self, processes: list[Process], levels: list[int]) -> None:
        if not levels or any(level <= 0 for level in levels):
            raise ValueError("levels must be a non-empty list of positive integers")
        self.processes = sorted(processes, key=lambda process: (process.arrival_time, process.pid))
        self.levels = levels
        self.context_switches = 0

    @staticmethod
    def _append_gantt(gantt: list[GanttEntry], pid: int, level: int, start: int, end: int) -> None:
        if gantt and gantt[-1].pid == pid and gantt[-1].end == start and gantt[-1].queue_level == level:
            gantt[-1].end = end
        else:
            gantt.append(GanttEntry(pid=pid, start=start, end=end, queue_level=level))

    def run(self) -> list[GanttEntry]:
        try:
            gantt: list[GanttEntry] = []
            queues: list[deque[Process]] = [deque() for _ in self.levels]
            process_levels: dict[int, int] = {}

            total = len(self.processes)
            completed = 0
            index = 0
            clock = 0
            previous_pid: int | None = None

            def enqueue_arrivals(current_clock: int) -> None:
                nonlocal index
                while index < total and self.processes[index].arrival_time <= current_clock:
                    arriving = self.processes[index]
                    arriving.state = ProcessState.READY
                    queues[0].append(arriving)
                    process_levels[arriving.pid] = 0
                    index += 1

            enqueue_arrivals(clock)

            while completed < total:
                selected_level: int | None = None
                for level_index, queue in enumerate(queues):
                    if queue:
                        selected_level = level_index
                        break

                if selected_level is None:
                    if index < total:
                        clock = self.processes[index].arrival_time
                        enqueue_arrivals(clock)
                        continue
                    break

                current = queues[selected_level].popleft()
                if current.start_time is None:
                    current.start_time = clock
                if previous_pid is not None and previous_pid != current.pid:
                    self.context_switches += 1

                current.state = ProcessState.RUNNING
                quantum = self.levels[selected_level]
                used_ticks = 0
                preempted = False

                while used_ticks < quantum and current.remaining_time > 0:
                    start = clock
                    clock += 1
                    used_ticks += 1
                    current.remaining_time -= 1
                    self._append_gantt(gantt=gantt, pid=current.pid, level=selected_level, start=start, end=clock)
                    enqueue_arrivals(clock)

                    if any(queues[higher_level] for higher_level in range(selected_level)):
                        preempted = True
                        break

                if current.remaining_time == 0:
                    current.state = ProcessState.DONE
                    current.finish_time = clock
                    completed += 1
                else:
                    current.state = ProcessState.READY
                    if used_ticks >= quantum and not preempted:
                        next_level = min(selected_level + 1, len(self.levels) - 1)
                    else:
                        next_level = selected_level
                    process_levels[current.pid] = next_level
                    queues[next_level].append(current)

                previous_pid = current.pid

            return gantt
        except Exception as exc:
            raise RuntimeError(f"MLFQ run failed: {exc}") from exc