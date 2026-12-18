"""CSV loading and validation for cafe menu records."""

from __future__ import annotations

import csv
import math
from collections.abc import Iterator
from pathlib import Path

from kzp_lab06.errors import DataError

MenuRecord = dict[str, str | float | int]

REQUIRED_FIELDS = [
    "name",
    "category",
    "price",
    "weight",
    "minutes",
]


def _required_text(
    row: dict[str | None, str | list[str] | None],
    field: str,
    line_number: int,
) -> str:
    """Return a normalized mandatory text field."""
    raw_value = row.get(field)

    if not isinstance(raw_value, str) or not raw_value.strip():
        raise DataError(
            "Відсутнє обов'язкове значення",
            line_number=line_number,
            field=field,
        )

    return raw_value.strip()


def _parse_float(
    row: dict[str | None, str | list[str] | None],
    field: str,
    line_number: int,
) -> float:
    """Convert a mandatory CSV field to a finite non-negative float."""
    value = _required_text(row, field, line_number)

    try:
        result = float(value)
    except ValueError as error:
        raise DataError(
            "Некоректне числове значення",
            line_number=line_number,
            field=field,
        ) from error

    if not math.isfinite(result):
        error = ValueError(f"{field} must be finite")
        raise DataError(
            "Число має бути скінченним",
            line_number=line_number,
            field=field,
        ) from error

    if result < 0:
        raise DataError(
            "Числове значення не може бути від'ємним",
            line_number=line_number,
            field=field,
        )

    return result


def _parse_int(
    row: dict[str | None, str | list[str] | None],
    field: str,
    line_number: int,
) -> int:
    """Convert a mandatory CSV field to a non-negative integer."""
    value = _required_text(row, field, line_number)

    try:
        result = int(value)
    except ValueError as error:
        raise DataError(
            "Некоректне ціле число",
            line_number=line_number,
            field=field,
        ) from error

    if result < 0:
        raise DataError(
            "Числове значення не може бути від'ємним",
            line_number=line_number,
            field=field,
        )

    return result


def iter_records(path: Path) -> Iterator[MenuRecord]:
    """Yield validated cafe menu records one by one from a UTF-8 CSV file."""
    try:
        with path.open("r", encoding="utf-8", newline="") as file:
            reader = csv.DictReader(file, strict=True)

            if reader.fieldnames is None:
                raise DataError("CSV-файл не містить заголовка")

            if reader.fieldnames != REQUIRED_FIELDS:
                raise DataError(
                    f"Некоректний CSV-заголовок: очікується {','.join(REQUIRED_FIELDS)}"
                )

            try:
                for row in reader:
                    line_number = reader.line_num

                    if None in row:
                        raise DataError(
                            "CSV-рядок містить зайві значення",
                            line_number=line_number,
                        )

                    yield {
                        "name": _required_text(
                            row,
                            "name",
                            line_number,
                        ),
                        "category": _required_text(
                            row,
                            "category",
                            line_number,
                        ),
                        "price": _parse_float(
                            row,
                            "price",
                            line_number,
                        ),
                        "weight": _parse_int(
                            row,
                            "weight",
                            line_number,
                        ),
                        "minutes": _parse_int(
                            row,
                            "minutes",
                            line_number,
                        ),
                    }

            except csv.Error as error:
                raise DataError(
                    "Пошкоджений CSV",
                    line_number=reader.line_num,
                ) from error

    except DataError:
        raise
    except OSError as error:
        raise DataError(f"Не вдалося прочитати файл '{path}'") from error


def load_records(path: Path) -> list[MenuRecord]:
    """Load all validated cafe menu records into memory."""
    return list(iter_records(path))
