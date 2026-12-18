"""Tests for cafe menu analysis."""

from pathlib import Path

import pytest

from kzp_lab06.analysis import (
    average_price_by_category,
    cheapest_item,
    filter_by_minutes,
    most_expensive_item,
    summarize,
    unique_categories,
)
from kzp_lab06.loader import load_records


@pytest.fixture
def records():
    """Return the control Lab 6 menu records."""
    return load_records(Path("data/input.csv"))


def test_filter_by_minutes(records) -> None:
    """Items prepared in at most 20 minutes are selected."""
    result = filter_by_minutes(records)

    assert len(result) == 6
    assert all(int(item["minutes"]) <= 20 for item in result)


def test_filter_includes_boundary_20(records) -> None:
    """The boundary value of 20 minutes is included."""
    result = filter_by_minutes(records)

    names = [str(item["name"]) for item in result]

    assert "Картопля по-селянськи" in names


def test_filter_custom_limit(records) -> None:
    """A custom preparation-time limit can be used."""
    result = filter_by_minutes(records, max_minutes=10)

    assert [item["name"] for item in result] == [
        "Капучино",
        "Лимонад",
    ]


def test_negative_limit_is_rejected(records) -> None:
    """Negative preparation-time limits are invalid."""
    with pytest.raises(ValueError, match="max_minutes"):
        filter_by_minutes(records, max_minutes=-1)


def test_unique_categories(records) -> None:
    """All unique categories are returned."""
    assert unique_categories(records) == {
        "Основні страви",
        "Напої",
        "Десерти",
        "Закуски",
    }


def test_average_price_by_category(records) -> None:
    """Average prices are calculated for each category."""
    result = average_price_by_category(records)

    assert result == {
        "Десерти": 115.0,
        "Закуски": 135.0,
        "Напої": 67.5,
        "Основні страви": 120.25,
    }


def test_cheapest_item(records) -> None:
    """The cheapest menu item is found."""
    result = cheapest_item(records)

    assert result is not None
    assert result["name"] == "Лимонад"
    assert result["price"] == 60.0


def test_most_expensive_item(records) -> None:
    """The most expensive menu item is found."""
    result = most_expensive_item(records)

    assert result is not None
    assert result["name"] == "Борщ український"
    assert result["price"] == 145.5


def test_empty_analysis() -> None:
    """Analysis functions support an empty collection."""
    assert filter_by_minutes([]) == []
    assert unique_categories([]) == set()
    assert average_price_by_category([]) == {}
    assert cheapest_item([]) is None
    assert most_expensive_item([]) is None


def test_summarize_uses_args_default_and_kwargs(records) -> None:
    """summarize supports *args, a default value and **kwargs."""
    result = summarize(
        records,
        "count",
        "selected_count",
        "cheapest",
        count="Кількість",
        selected_count="Швидкі",
        cheapest="Найдешевша",
    )

    assert result["Кількість"] == 7
    assert result["Швидкі"] == 6

    cheapest = result["Найдешевша"]
    assert isinstance(cheapest, dict)
    assert cheapest["name"] == "Лимонад"


def test_summarize_custom_default_parameter(records) -> None:
    """summarize accepts a custom max_minutes value."""
    result = summarize(
        records,
        "selected_count",
        max_minutes=10,
    )

    assert result["selected_count"] == 2


def test_summarize_rejects_unknown_metric(records) -> None:
    """Unknown metric names are rejected."""
    with pytest.raises(ValueError, match="Unknown metric"):
        summarize(records, "unknown")
