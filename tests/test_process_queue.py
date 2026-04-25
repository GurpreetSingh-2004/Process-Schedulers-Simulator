from process import Process
from process_queue import ProcessQueue


def test_get_arrived_filters_by_tick() -> None:
    queue = ProcessQueue()
    queue.insert(Process(pid=1, arrival_time=0, burst_time=5, priority=2))
    queue.insert(Process(pid=2, arrival_time=3, burst_time=4, priority=1))
    queue.insert(Process(pid=3, arrival_time=7, burst_time=2, priority=3))

    arrived = queue.get_arrived(3)

    assert [process.pid for process in arrived] == [1, 2]


def test_comparator_ordering_for_peek_and_pop() -> None:
    queue = ProcessQueue()
    queue.insert(Process(pid=10, arrival_time=0, burst_time=5, priority=3))
    queue.insert(Process(pid=11, arrival_time=0, burst_time=2, priority=1))
    queue.insert(Process(pid=12, arrival_time=0, burst_time=3, priority=2))

    comparator = lambda process: (process.priority, process.pid)

    assert queue.peek(comparator).pid == 11
    assert queue.pop(comparator).pid == 11
    assert queue.pop(comparator).pid == 12
    assert queue.pop(comparator).pid == 10
    assert queue.pop(comparator) is None