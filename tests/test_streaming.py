"""Tests for streaming CSV processing."""

from itertools import islice
from pathlib import Path

import pytest

from kzp_lab06.loader import iter_records, load_records
from kzp_lab06.streaming import analyze_streaming, batched_records


def test_iter_records_matches_load_records() -> None:
    """Generator produces the same ordered records as the list loader."""
    path = Path("data/input.csv")

    assert list(iter_records(path)) == load_records(path)


def test_iter_records_can_be_consumed_partially() -> None:
    """Generator supports partial consumption."""
    records = list(
        islice(
            iter_records(Path("data/input.csv")),
            2,
        )
    )

    assert len(records) == 2
    assert records[0]["name"] == "Борщ український"
    assert records[1]["name"] == "Капучино"


def test_batched_records() -> None:
    """Batch processing preserves all records and order."""
    batches = list(
        batched_records(
            Path("data/input.csv"),
            batch_size=3,
        )
    )

    assert [len(batch) for batch in batches] == [3, 3, 1]

    names = [record["name"] for batch in batches for record in batch]

    assert names[0] == "Борщ український"
    assert names[-1] == "Чізкейк"


def test_invalid_batch_size() -> None:
    """Batch size must be positive."""
    with pytest.raises(ValueError, match="batch_size"):
        list(
            batched_records(
                Path("data/input.csv"),
                batch_size=0,
            )
        )


def test_streaming_control_result() -> None:
    """Streaming analysis calculates the Lab 6 control values."""
    result = analyze_streaming(Path("data/input.csv"))

    assert result.count == 7
    assert result.selected_count == 6
    assert result.categories == frozenset(
        {
            "Основні страви",
            "Напої",
            "Десерти",
            "Закуски",
        }
    )

    assert result.average_price_by_category == {
        "Десерти": 115.0,
        "Закуски": 135.0,
        "Напої": 67.5,
        "Основні страви": 120.25,
    }

    assert result.cheapest_name == "Лимонад"
    assert result.cheapest_price == 60.0

    assert result.most_expensive_name == "Борщ український"
    assert result.most_expensive_price == 145.5


@pytest.mark.parametrize("batch_size", [1, 2, 3, 100])
def test_different_batch_sizes_produce_same_result(
    batch_size: int,
) -> None:
    """Streaming result does not depend on batch size."""
    expected = analyze_streaming(
        Path("data/input.csv"),
        batch_size=1,
    )

    actual = analyze_streaming(
        Path("data/input.csv"),
        batch_size=batch_size,
    )

    assert actual == expected
