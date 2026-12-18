"""Custom exceptions for Lab 6 data processing."""


class DataError(Exception):
    """Raised when CSV data cannot be loaded or validated."""

    def __init__(
        self,
        message: str,
        *,
        line_number: int | None = None,
        field: str | None = None,
    ) -> None:
        """Create a data error with optional CSV context."""
        self.line_number = line_number
        self.field = field

        details: list[str] = []

        if line_number is not None:
            details.append(f"рядок {line_number}")

        if field is not None:
            details.append(f"поле '{field}'")

        if details:
            message = f"{message} ({', '.join(details)})"

        super().__init__(message)
