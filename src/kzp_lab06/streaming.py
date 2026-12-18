"""Streaming analysis for large cafe menu CSV files."""

from __future__ import annotations

from dataclasses import dataclass
from itertools import islice
from pathlib import Path

from kzp_lab06.loader import MenuRecord, iter_records


@dataclass(frozen=True)
class StreamingSummary:
    """Aggregated Lab 6 results produced without storing all records."""

    count: int
    categories: frozenset[str]
    average_price_by_category: dict[str, float]
    selected_count: int
    cheapest_name: str | None
    cheapest_price: float | None
    most_expensive_name: str | None
    most_expensive_price: float | None


def batched_records(
    path: Path,
    batch_size: int = 1000,
):
    """Yield lists of records in bounded-size batches."""
    if batch_size <= 0:
        raise ValueError("batch_size must be positive")

    iterator = iter_records(path)

    while True:
        batch = list(islice(iterator, batch_size))

        if not batch:
            break

        yield batch


def analyze_streaming(
    path: Path,
    *,
    max_minutes: int = 20,
    batch_size: int = 1000,
) -> StreamingSummary:
    """Analyze a CSV incrementally without storing all rows."""
    if max_minutes < 0:
        raise ValueError("max_minutes cannot be negative")

    count = 0
    selected_count = 0

    categories: set[str] = set()
    price_sums: dict[str, float] = {}
    price_counts: dict[str, int] = {}

    cheapest: MenuRecord | None = None
    most_expensive: MenuRecord | None = None

    for batch in batched_records(path, batch_size=batch_size):
        for record in batch:
            count += 1

            category = str(record["category"])
            price = float(record["price"])
            minutes = int(record["minutes"])

            categories.add(category)

            price_sums[category] = price_sums.get(category, 0.0) + price
            price_counts[category] = price_counts.get(category, 0) + 1

            if minutes <= max_minutes:
                selected_count += 1

            if cheapest is None or price < float(cheapest["price"]):
                cheapest = record

            if most_expensive is None or price > float(most_expensive["price"]):
                most_expensive = record

    averages = {
        category: price_sums[category] / price_counts[category] for category in sorted(categories)
    }

    return StreamingSummary(
        count=count,
        categories=frozenset(categories),
        average_price_by_category=averages,
        selected_count=selected_count,
        cheapest_name=(str(cheapest["name"]) if cheapest is not None else None),
        cheapest_price=(float(cheapest["price"]) if cheapest is not None else None),
        most_expensive_name=(str(most_expensive["name"]) if most_expensive is not None else None),
        most_expensive_price=(
            float(most_expensive["price"]) if most_expensive is not None else None
        ),
    )
