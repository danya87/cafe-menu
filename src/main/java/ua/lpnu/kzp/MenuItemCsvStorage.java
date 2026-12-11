package ua.lpnu.kzp;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Читання CSV-файлів для MenuItemRecord.
 */
public final class MenuItemCsvStorage {

    private static final List<String> EXPECTED_HEADER = List.of(
            "категорія",
            "назва",
            "час готування",
            "ціна",
            "вага");

    private MenuItemCsvStorage() {
    }

    /**
     * Читає CSV-файл у UTF-8 і відновлює записи меню.
     *
     * @param path шлях до CSV-файла
     * @return відновлені записи
     * @throws DataStorageException якщо файл або CSV некоректні
     */
    public static List<MenuItemRecord> read(Path path)
            throws DataStorageException {

        Objects.requireNonNull(
                path,
                "path cannot be null");

        try {
            String csv = Files.readString(
                    path,
                    StandardCharsets.UTF_8);

            return parse(csv);

        } catch (IOException exception) {
            throw new DataStorageException(
                    "Cannot read CSV file: " + path,
                    exception);
        }
    }

    /**
     * Відновлює записи з CSV-документа.
     *
     * @param csv CSV-документ
     * @return записи меню
     * @throws DataStorageException якщо CSV некоректний
     */
    public static List<MenuItemRecord> parse(String csv)
            throws DataStorageException {

        Objects.requireNonNull(
                csv,
                "csv cannot be null");

        if (csv.isEmpty()) {
            return List.of();
        }

        List<List<String>> rows =
                CsvParser.parseDocument(csv);

        if (rows.isEmpty()) {
            return List.of();
        }

        validateHeader(rows.get(0));

        List<MenuItemRecord> result =
                new ArrayList<>();

        for (int index = 1;
                index < rows.size();
                index++) {

            result.add(
                    MenuItemRecord.fromFields(
                            rows.get(index)));
        }

        return List.copyOf(result);
    }

    private static void validateHeader(
            List<String> actualHeader)
            throws DataStorageException {

        if (!EXPECTED_HEADER.equals(actualHeader)) {
            throw new DataStorageException(
                    "Unexpected CSV header: "
                            + actualHeader);
        }
    }
}