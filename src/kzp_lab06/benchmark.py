"""Benchmark in-memory and streaming analysis for Lab 6."""

from __future__ import annotations

import csv
import time
import tracemalloc
from dataclasses import dataclass
from itertools import cycle, islice
from pathlib import Path

from kzp_lab06.analysis import (
    average_price_by_category,
    cheapest_item,
    filter_by_minutes,
    most_expensive_item,
    unique_categories,
)
from kzp_lab06.loader import load_records
from kzp_lab06.streaming import StreamingSummary, analyze_streaming


@dataclass(frozen=True)
class BenchmarkMeasurement:
    """Time and peak-memory measurement."""

    seconds: float
    peak_mebibytes: float


@dataclass(frozen=True)
class BenchmarkResult:
    """Combined benchmark output."""

    record_count: int
    in_memory: BenchmarkMeasurement
    streaming: BenchmarkMeasurement
    results_equal: bool


SOURCE_ROWS = [
    ["Борщ український", "Основні страви", "145.50", "350", "25"],
    ["Капучино", "Напої", "75.00", "250", "7"],
    ["Сирники", "Десерти", "120.00", "220", "15"],
    ['Салат "Цезар", класичний', "Закуски", "135.00", "200", "12"],
    ["Лимонад", "Напої", "60.00", "400", "5"],
    ["Картопля по-селянськи", "Основні страви", "95.00", "300", "20"],
    ["Чізкейк", "Десерти", "110.00", "180", "18"],
]


def generate_large_csv(path: Path, record_count: int) -> None:
    """Generate a deterministic large CSV file."""
    if record_count < 0:
        raise ValueError("record_count cannot be negative")

    path.parent.mkdir(parents=True, exist_ok=True)

    with path.open(
        "w",
        encoding="utf-8",
        newline="",
    ) as file:
        writer = csv.writer(file)
        writer.writerow(["name", "category", "price", "weight", "minutes"])

        rows = islice(cycle(SOURCE_ROWS), record_count)
        writer.writerows(rows)


def _measure(function):
    """Measure execution time and peak Python memory."""
    tracemalloc.start()
    started = time.perf_counter()

    result = function()

    seconds = time.perf_counter() - started
    _, peak = tracemalloc.get_traced_memory()
    tracemalloc.stop()

    return (
        result,
        BenchmarkMeasurement(
            seconds=seconds,
            peak_mebibytes=peak / (1024 * 1024),
        ),
    )


def _in_memory_summary(path: Path) -> StreamingSummary:
    """Produce the same logical summary using the list-based approach."""
    records = load_records(path)

    cheapest = cheapest_item(records)
    most_expensive = most_expensive_item(records)

    return StreamingSummary(
        count=len(records),
        categories=frozenset(unique_categories(records)),
        average_price_by_category=average_price_by_category(records),
        selected_count=len(filter_by_minutes(records)),
        cheapest_name=(str(cheapest["name"]) if cheapest is not None else None),
        cheapest_price=(float(cheapest["price"]) if cheapest is not None else None),
        most_expensive_name=(str(most_expensive["name"]) if most_expensive is not None else None),
        most_expensive_price=(
            float(most_expensive["price"]) if most_expensive is not None else None
        ),
    )


def run_benchmark(
    path: Path,
    record_count: int = 100_000,
) -> BenchmarkResult:
    """Generate data and compare in-memory and streaming processing."""
    generate_large_csv(path, record_count)

    in_memory_result, in_memory_measurement = _measure(lambda: _in_memory_summary(path))

    streaming_result, streaming_measurement = _measure(lambda: analyze_streaming(path))

    return BenchmarkResult(
        record_count=record_count,
        in_memory=in_memory_measurement,
        streaming=streaming_measurement,
        results_equal=in_memory_result == streaming_result,
    )


def main() -> int:
    """Run the Lab 6 benchmark and print actual measurements."""
    path = Path("reports/benchmark-input.csv")

    result = run_benchmark(path)

    print("Benchmark Lab 6")
    print(f"Records: {result.record_count}")
    print()
    print("In-memory:")
    print(f"  time: {result.in_memory.seconds:.6f} s")
    print(f"  peak memory: {result.in_memory.peak_mebibytes:.3f} MiB")
    print()
    print("Streaming:")
    print(f"  time: {result.streaming.seconds:.6f} s")
    print(f"  peak memory: {result.streaming.peak_mebibytes:.3f} MiB")
    print()
    print(f"Results equal: {result.results_equal}")

    return 0


if __name__ == "__main__":
    raise SystemExit(main())
