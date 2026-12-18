"""Deterministic text report generation for Lab 6."""

from __future__ import annotations

from pathlib import Path

from kzp_lab06.analysis import (
    average_price_by_category,
    cheapest_item,
    filter_by_minutes,
    most_expensive_item,
    unique_categories,
)
from kzp_lab06.errors import DataError
from kzp_lab06.loader import MenuRecord


def _format_item(record: MenuRecord | None) -> str:
    """Format a menu record for the text report."""
    if record is None:
        return "немає"

    return f"{record['name']} — {float(record['price']):.2f} грн"


def build_report(records: list[MenuRecord]) -> str:
    """Build the complete deterministic Lab 6 report."""
    categories = unique_categories(records)
    averages = average_price_by_category(records)
    selected = filter_by_minutes(records)

    lines = [
        "Меню кафе — лабораторна робота №6",
        "Варіант 5",
        "",
        f"Кількість записів: {len(records)}",
        f"Кількість категорій: {len(categories)}",
        (f"Найдешевша позиція: {_format_item(cheapest_item(records))}"),
        (f"Найдорожча позиція: {_format_item(most_expensive_item(records))}"),
        "",
        "Середня ціна за категоріями:",
    ]

    if averages:
        for category in sorted(averages):
            lines.append(f"{category}: {averages[category]:.2f}")
    else:
        lines.append("немає")

    lines.extend(
        [
            "",
            "Відбір: minutes <= 20",
            f"Кількість відібраних записів: {len(selected)}",
        ]
    )

    if selected:
        for record in selected:
            lines.append(
                f"{record['name']}: "
                f"price={float(record['price']):.2f}, "
                f"minutes={int(record['minutes'])}"
            )
    else:
        lines.append("немає")

    return "\n".join(lines) + "\n"


def write_report(
    records: list[MenuRecord],
    path: Path,
) -> None:
    """Write the Lab 6 report as UTF-8 text with LF endings."""
    try:
        path.parent.mkdir(parents=True, exist_ok=True)

        with path.open(
            "w",
            encoding="utf-8",
            newline="\n",
        ) as file:
            file.write(build_report(records))

    except OSError as error:
        raise DataError(f"Не вдалося записати звіт '{path}'") from error
