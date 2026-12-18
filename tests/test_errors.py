"""Tests for DataError."""

from kzp_lab06.errors import DataError


def test_data_error_contains_message() -> None:
    """Error keeps the supplied message."""
    error = DataError("Помилка даних")

    assert "Помилка даних" in str(error)


def test_data_error_contains_line_and_field() -> None:
    """Error includes CSV line and field context."""
    error = DataError(
        "Некоректне значення",
        line_number=3,
        field="price",
    )

    assert "рядок 3" in str(error)
    assert "price" in str(error)
    assert error.line_number == 3
    assert error.field == "price"
