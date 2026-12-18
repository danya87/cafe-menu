"""Tests for the Lab 6 command-line interface."""

from pathlib import Path

from kzp_lab06.cli import main


def test_cli_success(
    tmp_path: Path,
    capsys,
) -> None:
    """CLI returns zero and creates a report."""
    output = tmp_path / "summary.txt"

    result = main(
        [
            "data/input.csv",
            str(output),
        ]
    )

    captured = capsys.readouterr()

    assert result == 0
    assert output.exists()
    assert "Меню кафе" in captured.out
    assert captured.err == ""


def test_cli_missing_file_returns_two(
    tmp_path: Path,
    capsys,
) -> None:
    """Missing input file produces an expected CLI error."""
    missing = tmp_path / "missing.csv"
    output = tmp_path / "summary.txt"

    result = main(
        [
            str(missing),
            str(output),
        ]
    )

    captured = capsys.readouterr()

    assert result == 2
    assert "Помилка:" in captured.err
    assert not output.exists()
