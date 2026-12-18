"""Command-line interface for KZP Lab 6."""

from __future__ import annotations

import argparse
import sys
from pathlib import Path
from collections.abc import Sequence

from kzp_lab06.errors import DataError
from kzp_lab06.loader import load_records
from kzp_lab06.reporting import write_report


def build_parser() -> argparse.ArgumentParser:
    """Create the command-line argument parser."""
    parser = argparse.ArgumentParser(description="KZP Lab 6 — Меню кафе")

    parser.add_argument(
        "input",
        nargs="?",
        type=Path,
        default=Path("data/input.csv"),
        help="шлях до вхідного CSV",
    )

    parser.add_argument(
        "output",
        nargs="?",
        type=Path,
        default=Path("reports/summary.txt"),
        help="шлях до текстового звіту",
    )

    return parser


def main(argv: Sequence[str] | None = None) -> int:
    """Run the Lab 6 command-line application."""
    parser = build_parser()
    args = parser.parse_args(argv)

    try:
        records = load_records(args.input)
        write_report(records, args.output)
    except DataError as error:
        print(f"Помилка: {error}", file=sys.stderr)
        return 2

    print("KZP Lab 6 — Меню кафе")
    print(f"Звіт збережено: {args.output}")

    return 0


if __name__ == "__main__":
    raise SystemExit(main())
