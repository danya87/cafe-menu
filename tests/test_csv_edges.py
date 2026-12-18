"""CSV edge-case tests for Lab 6."""

from pathlib import Path

import pytest

from kzp_lab06.errors import DataError
from kzp_lab06.loader import load_records


def write_bytes(tmp_path: Path, content: bytes) -> Path:
    """Write raw CSV bytes to a temporary file."""
    path = tmp_path / "input.csv"
    path.write_bytes(content)
    return path


def write_text(tmp_path: Path, content: str) -> Path:
    """Write UTF-8 CSV text to a temporary file."""
    path = tmp_path / "input.csv"
    path.write_text(content, encoding="utf-8", newline="")
    return path


def test_lf_line_endings(tmp_path: Path) -> None:
    """LF CSV is parsed correctly."""
    path = write_bytes(
        tmp_path,
        ("name,category,price,weight,minutes\nКапучино,Напої,75.0,250,7\n").encode("utf-8"),
    )

    records = load_records(path)

    assert len(records) == 1
    assert records[0]["name"] == "Капучино"


def test_crlf_line_endings(tmp_path: Path) -> None:
    """CRLF CSV is parsed correctly."""
    path = write_bytes(
        tmp_path,
        ("name,category,price,weight,minutes\r\nКапучино,Напої,75.0,250,7\r\n").encode("utf-8"),
    )

    records = load_records(path)

    assert len(records) == 1
    assert records[0]["minutes"] == 7


def test_quoted_field_with_comma(tmp_path: Path) -> None:
    """Comma inside quoted text belongs to one field."""
    path = write_text(
        tmp_path,
        ('name,category,price,weight,minutes\n"Салат Цезар, класичний",Закуски,135.0,200,12\n'),
    )

    records = load_records(path)

    assert records[0]["name"] == "Салат Цезар, класичний"


def test_escaped_double_quotes(tmp_path: Path) -> None:
    """Escaped double quotes are decoded by csv.DictReader."""
    path = write_text(
        tmp_path,
        ('name,category,price,weight,minutes\n"Салат ""Цезар""",Закуски,135.0,200,12\n'),
    )

    records = load_records(path)

    assert records[0]["name"] == 'Салат "Цезар"'


def test_duplicate_records_are_preserved(tmp_path: Path) -> None:
    """Duplicate rows remain separate records."""
    path = write_text(
        tmp_path,
        (
            "name,category,price,weight,minutes\n"
            "Лимонад,Напої,60.0,400,5\n"
            "Лимонад,Напої,60.0,400,5\n"
        ),
    )

    records = load_records(path)

    assert len(records) == 2
    assert records[0] == records[1]


def test_missing_last_value_is_rejected(tmp_path: Path) -> None:
    """Missing trailing value is reported as a data error."""
    path = write_text(
        tmp_path,
        ("name,category,price,weight,minutes\nЛимонад,Напої,60.0,400\n"),
    )

    with pytest.raises(DataError) as error_info:
        load_records(path)

    assert "minutes" in str(error_info.value)


def test_extra_value_is_rejected(tmp_path: Path) -> None:
    """Extra CSV value is rejected."""
    path = write_text(
        tmp_path,
        ("name,category,price,weight,minutes\nЛимонад,Напої,60.0,400,5,extra\n"),
    )

    with pytest.raises(DataError, match="зайві"):
        load_records(path)


def test_malformed_quoted_csv_is_rejected(tmp_path: Path) -> None:
    """Malformed quoted CSV is wrapped in DataError."""
    path = write_text(
        tmp_path,
        ('name,category,price,weight,minutes\n"Лимонад,Напої,60.0,400,5\n'),
    )

    with pytest.raises(DataError, match="Пошкоджений CSV") as error_info:
        load_records(path)

    assert error_info.value.__cause__ is not None


def test_text_fields_are_trimmed(tmp_path: Path) -> None:
    """Mandatory text values are normalized with strip()."""
    path = write_text(
        tmp_path,
        ("name,category,price,weight,minutes\n  Лимонад  ,  Напої  ,60.0,400,5\n"),
    )

    records = load_records(path)

    assert records[0]["name"] == "Лимонад"
    assert records[0]["category"] == "Напої"


def test_zero_numeric_values_are_valid(tmp_path: Path) -> None:
    """Zero is accepted as a valid boundary numeric value."""
    path = write_text(
        tmp_path,
        ("name,category,price,weight,minutes\nВода,Напої,0.0,0,0\n"),
    )

    records = load_records(path)

    assert records[0]["price"] == 0.0
    assert records[0]["weight"] == 0
    assert records[0]["minutes"] == 0
