"""Tests for Lab 6 benchmark helpers."""

from pathlib import Path

from kzp_lab06.benchmark import generate_large_csv, run_benchmark
from kzp_lab06.loader import load_records


def test_generate_large_csv(tmp_path: Path) -> None:
    """Benchmark CSV generator creates the requested number of records."""
    path = tmp_path / "large.csv"

    generate_large_csv(path, 25)

    records = load_records(path)

    assert len(records) == 25


def test_benchmark_results_are_equal(tmp_path: Path) -> None:
    """Streaming and in-memory analyses produce equal results."""
    path = tmp_path / "benchmark.csv"

    result = run_benchmark(
        path,
        record_count=1_000,
    )

    assert result.record_count == 1_000
    assert result.results_equal is True

    assert result.in_memory.seconds >= 0
    assert result.streaming.seconds >= 0

    assert result.in_memory.peak_mebibytes >= 0
    assert result.streaming.peak_mebibytes >= 0
