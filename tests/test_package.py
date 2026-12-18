"""Basic package tests for Lab 6."""

import kzp_lab06
from kzp_lab06.cli import main


def test_package_import() -> None:
    """Package can be imported."""
    assert kzp_lab06 is not None


def test_cli_main_returns_success(capsys) -> None:
    """CLI entry point returns zero for the initial smoke test."""
    result = main()

    captured = capsys.readouterr()

    assert result == 0
    assert "Меню кафе" in captured.out
