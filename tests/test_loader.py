"""Tests for CSV loading and validation."""

from pathlib import Path

import pytest

from kzp_lab06.errors import DataError
from kzp_lab06.loader import load_records


def write_csv(tmp_path: Path, content: str) -> Path:
    """Write temporary UTF-8 CSV content."""
    path = tmp_path / "input.csv"
    path.write_text(content, encoding="utf-8")
    return path


def test_load_valid_csv() -> None:
    """Control CSV is loaded and converted to typed values."""
    records = load_records(Path("data/input.csv"))

    assert len(records) == 7

    first = records[0]

    assert first["name"] == "Борщ український"
    assert first["category"] == "Основні страви"
    assert first["price"] == 145.50
    assert first["weight"] == 350
    assert first["minutes"] == 25

    assert isinstance(first["price"], float)
    assert isinstance(first["weight"], int)
    assert isinstance(first["minutes"], int)


def test_header_only_returns_empty_list(tmp_path: Path) -> None:
    """CSV containing only the correct header is valid."""
    path = write_csv(
        tmp_path,
        "name,category,price,weight,minutes\n",
    )

    assert load_records(path) == []


def test_empty_file_is_rejected(tmp_path: Path) -> None:
    """Completely empty CSV has no required header."""
    path = write_csv(tmp_path, "")

    with pytest.raises(DataError, match="заголовка"):
        load_records(path)


def test_wrong_header_is_rejected(tmp_path: Path) -> None:
    """Wrong CSV columns are rejected."""
    path = write_csv(
        tmp_path,
        "name,category,price,minutes\nБорщ,Основні страви,145.50,25\n",
    )

    with pytest.raises(DataError, match="заголовок"):
        load_records(path)


def test_invalid_price_has_value_error_cause(tmp_path: Path) -> None:
    """Invalid floating-point value preserves ValueError as the cause."""
    path = write_csv(
        tmp_path,
        "name,category,price,weight,minutes\nБорщ,Основні страви,abc,350,25\n",
    )

    with pytest.raises(DataError) as error_info:
        load_records(path)

    assert "price" in str(error_info.value)
    assert "рядок 2" in str(error_info.value)
    assert isinstance(error_info.value.__cause__, ValueError)


def test_invalid_integer_has_value_error_cause(tmp_path: Path) -> None:
    """Invalid integer value preserves ValueError as the cause."""
    path = write_csv(
        tmp_path,
        "name,category,price,weight,minutes\nБорщ,Основні страви,145.50,heavy,25\n",
    )

    with pytest.raises(DataError) as error_info:
        load_records(path)

    assert "weight" in str(error_info.value)
    assert isinstance(error_info.value.__cause__, ValueError)


def test_missing_value_is_rejected(tmp_path: Path) -> None:
    """Missing mandatory value is rejected."""
    path = write_csv(
        tmp_path,
        "name,category,price,weight,minutes\nБорщ,Основні страви,145.50,,25\n",
    )

    with pytest.raises(DataError) as error_info:
        load_records(path)

    assert "weight" in str(error_info.value)


def test_negative_value_is_rejected(tmp_path: Path) -> None:
    """Negative numeric values are rejected."""
    path = write_csv(
        tmp_path,
        "name,category,price,weight,minutes\nБорщ,Основні страви,-1.0,350,25\n",
    )

    with pytest.raises(DataError, match="від'ємним"):
        load_records(path)


@pytest.mark.parametrize("value", ["nan", "inf", "-inf"])
def test_non_finite_price_is_rejected(
    tmp_path: Path,
    value: str,
) -> None:
    """NaN and infinities are rejected."""
    path = write_csv(
        tmp_path,
        f"name,category,price,weight,minutes\nБорщ,Основні страви,{value},350,25\n",
    )

    with pytest.raises(DataError) as error_info:
        load_records(path)

    assert "скінченним" in str(error_info.value)
    assert isinstance(error_info.value.__cause__, ValueError)


def test_quoted_name_with_comma_and_quotes() -> None:
    """Quoted CSV text is decoded by the standard csv module."""
    records = load_records(Path("data/input.csv"))

    assert records[3]["name"] == 'Салат "Цезар", класичний'


def test_missing_file_preserves_os_error_cause(tmp_path: Path) -> None:
    """File errors are wrapped without losing the original cause."""
    path = tmp_path / "missing.csv"

    with pytest.raises(DataError) as error_info:
        load_records(path)

    assert isinstance(error_info.value.__cause__, OSError)
