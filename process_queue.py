from __future__ import annotations

from collections.abc import Callable

from process import Process


Comparator = Callable[[Process], tuple | int | float]


class ProcessQueue:
    def __init__(self) -> None:
        self._queue: list[Process] = []

    def insert(self, process: Process) -> None:
        self._queue.append(process)

    def peek(self, comparator: Comparator) -> Process | None:
        if not self._queue:
            return None
        selected_index = min(range(len(self._queue)), key=lambda idx: comparator(self._queue[idx]))
        return self._queue[selected_index]

    def pop(self, comparator: Comparator) -> Process | None:
        if not self._queue:
            return None
        selected_index = min(range(len(self._queue)), key=lambda idx: comparator(self._queue[idx]))
        return self._queue.pop(selected_index)

    def get_arrived(self, tick: int) -> list[Process]:
        return [process for process in self._queue if process.arrival_time <= tick]