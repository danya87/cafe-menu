"""Analysis functions for cafe menu records."""

from __future__ import annotations

from kzp_lab06.loader import MenuRecord


def filter_by_minutes(
    records: list[MenuRecord],
    max_minutes: int = 20,
) -> list[MenuRecord]:
    """Return menu records prepared within the specified time."""
    if max_minutes < 0:
        raise ValueError("max_minutes cannot be negative")

    return [record for record in records if int(record["minutes"]) <= max_minutes]


def unique_categories(records: list[MenuRecord]) -> set[str]:
    """Return unique menu categories."""
    return {str(record["category"]) for record in records}


def average_price_by_category(
    records: list[MenuRecord],
) -> dict[str, float]:
    """Return average menu price for every category."""
    categories = sorted(unique_categories(records))

    return {
        category: sum(
            float(record["price"]) for record in records if record["category"] == category
        )
        / sum(1 for record in records if record["category"] == category)
        for category in categories
    }


def cheapest_item(records: list[MenuRecord]) -> MenuRecord | None:
    """Return the cheapest menu item or None for an empty list."""
    return min(
        records,
        key=lambda record: float(record["price"]),
        default=None,
    )


def most_expensive_item(
    records: list[MenuRecord],
) -> MenuRecord | None:
    """Return the most expensive menu item or None for an empty list."""
    return max(
        records,
        key=lambda record: float(record["price"]),
        default=None,
    )


def summarize(
    records: list[MenuRecord],
    *metrics: str,
    max_minutes: int = 20,
    **labels: str,
) -> dict[str, object]:
    """Calculate selected metrics with custom result labels."""
    available: dict[str, object] = {
        "count": len(records),
        "category_count": len(unique_categories(records)),
        "selected_count": len(filter_by_minutes(records, max_minutes=max_minutes)),
        "cheapest": cheapest_item(records),
        "most_expensive": most_expensive_item(records),
    }

    result: dict[str, object] = {}

    for metric in metrics:
        if metric not in available:
            raise ValueError(f"Unknown metric: {metric}")

        label = labels.get(metric, metric)
        result[label] = available[metric]

    return result
