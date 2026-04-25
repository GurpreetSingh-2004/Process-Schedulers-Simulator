from __future__ import annotations

from process import Process


class Metrics:
    def __init__(self, processes: list[Process], total_time: int) -> None:
        self.processes = processes
        self.total_time = total_time
        self.avg_waiting = self._average([process.waiting_time for process in processes])
        self.avg_turnaround = self._average([process.turnaround_time for process in processes])
        self.avg_response = self._average([process.response_time for process in processes])
        self.cpu_utilisation = self._compute_cpu_utilisation()
        self.throughput = self._compute_throughput()

    @staticmethod
    def _average(values: list[int | None]) -> float:
        resolved = [value for value in values if value is not None]
        return sum(resolved) / len(resolved) if resolved else 0.0

    def _compute_cpu_utilisation(self) -> float:
        if self.total_time <= 0:
            return 0.0
        busy = sum(process.burst_time for process in self.processes)
        return (busy / self.total_time) * 100.0

    def _compute_throughput(self) -> float:
        if self.total_time <= 0:
            return 0.0
        return len(self.processes) / self.total_time

    def compare(self, other: "Metrics") -> dict[str, float]:
        return {
            "avg_waiting_delta": self.avg_waiting - other.avg_waiting,
            "avg_turnaround_delta": self.avg_turnaround - other.avg_turnaround,
            "avg_response_delta": self.avg_response - other.avg_response,
            "cpu_utilisation_delta": self.cpu_utilisation - other.cpu_utilisation,
            "throughput_delta": self.throughput - other.throughput,
        }