package ua.lpnu.kzp;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Універсальний parser CSV-документів.
 */
public final class CsvParser {

    private CsvParser() {
    }

    /**
     * Розбирає один логічний CSV-запис.
     *
     * @param record CSV-запис
     * @return список полів
     * @throws DataStorageException якщо CSV некоректний
     */
    public static List<String> parseRecord(String record)
            throws DataStorageException {

        Objects.requireNonNull(record, "record cannot be null");

        List<List<String>> rows = parseDocument(record);

        if (rows.size() != 1) {
            throw new DataStorageException(
                    "Expected exactly one CSV record");
        }

        return rows.get(0);
    }

    /**
     * Розбирає повний CSV-документ.
     *
     * Підтримує:
     * comma, quoted fields, escaped quotes,
     * LF, CRLF та multiline fields.
     *
     * @param csv CSV-документ
     * @return список записів
     * @throws DataStorageException якщо CSV некоректний
     */
    public static List<List<String>> parseDocument(String csv)
            throws DataStorageException {

        Objects.requireNonNull(csv, "csv cannot be null");

        if (csv.isEmpty()) {
            return List.of();
        }

        List<List<String>> rows = new ArrayList<>();
        List<String> currentRow = new ArrayList<>();
        StringBuilder field = new StringBuilder();

        boolean quoted = false;
        boolean quoteClosed = false;

        int index = 0;

        while (index < csv.length()) {
            char current = csv.charAt(index);

            if (quoted) {
                if (current == '"') {
                    if (index + 1 < csv.length()
                            && csv.charAt(index + 1) == '"') {

                        field.append('"');
                        index += 2;
                        continue;
                    }

                    quoted = false;
                    quoteClosed = true;
                    index++;
                    continue;
                }

                field.append(current);
                index++;
                continue;
            }

            if (quoteClosed) {
                if (current == ',') {
                    currentRow.add(field.toString());
                    field.setLength(0);
                    quoteClosed = false;
                    index++;
                    continue;
                }

                if (current == '\n' || current == '\r') {
                    currentRow.add(field.toString());
                    field.setLength(0);
                    quoteClosed = false;

                    rows.add(List.copyOf(currentRow));
                    currentRow.clear();

                    if (current == '\r'
                            && index + 1 < csv.length()
                            && csv.charAt(index + 1) == '\n') {
                        index++;
                    }

                    index++;
                    continue;
                }

                throw new DataStorageException(
                        "Unexpected character after closing CSV quote");
            }

            if (current == '"') {
                if (field.length() != 0) {
                    throw new DataStorageException(
                            "Unexpected CSV quote");
                }

                quoted = true;
                index++;
                continue;
            }

            if (current == ',') {
                currentRow.add(field.toString());
                field.setLength(0);
                index++;
                continue;
            }

            if (current == '\n' || current == '\r') {
                currentRow.add(field.toString());
                field.setLength(0);

                rows.add(List.copyOf(currentRow));
                currentRow.clear();

                if (current == '\r'
                        && index + 1 < csv.length()
                        && csv.charAt(index + 1) == '\n') {
                    index++;
                }

                index++;
                continue;
            }

            field.append(current);
            index++;
        }

        if (quoted) {
            throw new DataStorageException(
                    "Unclosed CSV quote");
        }

        if (quoteClosed
                || field.length() > 0
                || !currentRow.isEmpty()) {

            currentRow.add(field.toString());
            rows.add(List.copyOf(currentRow));
        }

        return List.copyOf(rows);
    }
}