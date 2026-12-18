"""Tests for deterministic report generation."""

from pathlib import Path

from kzp_lab06.loader import load_records
from kzp_lab06.reporting import build_report, write_report


def test_build_report_contains_expected_values() -> None:
    """Control records produce the expected report values."""
    records = load_records(Path("data/input.csv"))

    report = build_report(records)

    assert "Кількість записів: 7" in report
    assert "Кількість категорій: 4" in report
    assert "Лимонад — 60.00 грн" in report
    assert "Борщ український — 145.50 грн" in report
    assert "Напої: 67.50" in report
    assert "Основні страви: 120.25" in report
    assert "Кількість відібраних записів: 6" in report


def test_report_categories_have_stable_order() -> None:
    """Category output is deterministic."""
    records = load_records(Path("data/input.csv"))

    report = build_report(records)

    dessert = report.index("Десерти: 115.00")
    appetizer = report.index("Закуски: 135.00")
    drinks = report.index("Напої: 67.50")
    main = report.index("Основні страви: 120.25")

    assert dessert < appetizer < drinks < main


def test_empty_report() -> None:
    """Empty records still produce a valid report."""
    report = build_report([])

    assert "Кількість записів: 0" in report
    assert "Кількість категорій: 0" in report
    assert "Найдешевша позиція: немає" in report
    assert "Найдорожча позиція: немає" in report


def test_write_report_creates_utf8_file(tmp_path: Path) -> None:
    """Report is written to a created parent directory."""
    records = load_records(Path("data/input.csv"))
    path = tmp_path / "nested" / "summary.txt"

    write_report(records, path)

    content = path.read_text(encoding="utf-8")

    assert path.exists()
    assert "Меню кафе" in content
    assert "Лимонад" in content


def test_write_report_uses_lf(tmp_path: Path) -> None:
    """Generated report uses LF line endings."""
    records = load_records(Path("data/input.csv"))
    path = tmp_path / "summary.txt"

    write_report(records, path)

    data = path.read_bytes()

    assert b"\r\n" not in data
    assert b"\n" in data
