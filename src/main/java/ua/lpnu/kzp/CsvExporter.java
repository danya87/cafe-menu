package ua.lpnu.kzp;

import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Універсальний CSV-експортер для об'єктів,
 * поля яких позначені {@link CsvColumn}.
 *
 * @param <T> тип об'єктів
 */
public final class CsvExporter<T> {

    private final Class<T> type;
    private final List<Field> fields;

    /**
     * Створює експортер для заданого типу.
     *
     * @param type клас об'єктів
     * @throws DataStorageException якщо немає CSV-полів
     */
    public CsvExporter(Class<T> type)
            throws DataStorageException {

        this.type = Objects.requireNonNull(
                type,
                "type cannot be null");

        this.fields = Arrays.stream(type.getDeclaredFields())
                .filter(field ->
                        field.isAnnotationPresent(CsvColumn.class))
                .sorted(Comparator.comparing(Field::getName))
                .toList();

        if (fields.isEmpty()) {
            throw new DataStorageException(
                    "Class "
                            + type.getName()
                            + " has no @CsvColumn fields");
        }

        for (Field field : fields) {
            if (!field.trySetAccessible()) {
                throw new DataStorageException(
                        "Cannot access field: "
                                + field.getName());
            }
        }
    }

    /**
     * Формує CSV-заголовок.
     *
     * @return рядок заголовка
     */
    public String header() {
        return fields.stream()
                .map(field ->
                        field.getAnnotation(CsvColumn.class).value())
                .map(CsvExporter::escape)
                .reduce((left, right) -> left + "," + right)
                .orElse("");
    }

    /**
     * Перетворює список об'єктів у CSV.
     *
     * @param items об'єкти для експорту
     * @return CSV-документ
     * @throws DataStorageException якщо reflection-доступ завершився помилкою
     */
    public String toCsv(List<? extends T> items)
            throws DataStorageException {

        Objects.requireNonNull(
                items,
                "items cannot be null");

        StringBuilder result = new StringBuilder();

        result.append(header());

        for (T item : items) {
            Objects.requireNonNull(
                    item,
                    "CSV item cannot be null");

            result.append(System.lineSeparator());
            result.append(toRow(item));
        }

        return result.toString();
    }

    /**
     * Записує CSV у файл UTF-8.
     *
     * @param path шлях до файла
     * @param items об'єкти для експорту
     * @throws DataStorageException якщо файл неможливо записати
     */
    public void write(
            Path path,
            List<? extends T> items)
            throws DataStorageException {

        Objects.requireNonNull(
                path,
                "path cannot be null");

        try {
            Path parent = path.getParent();

            if (parent != null) {
                Files.createDirectories(parent);
            }

            Files.writeString(
                    path,
                    toCsv(items),
                    StandardCharsets.UTF_8);

        } catch (DataStorageException exception) {
            throw exception;

        } catch (Exception exception) {
            throw new DataStorageException(
                    "Cannot write CSV file: " + path,
                    exception);
        }
    }

    private String toRow(T item)
            throws DataStorageException {

        StringBuilder row = new StringBuilder();

        for (int index = 0; index < fields.size(); index++) {
            if (index > 0) {
                row.append(',');
            }

            Field field = fields.get(index);

            try {
                Object value = field.get(item);

                row.append(
                        escape(value == null
                                ? ""
                                : value.toString()));

            } catch (IllegalAccessException exception) {
                throw new DataStorageException(
                        "Cannot read field: "
                                + field.getName(),
                        exception);
            }
        }

        return row.toString();
    }

    /**
     * Екранує одне CSV-значення.
     *
     * @param value значення
     * @return CSV-безпечне значення
     */
    static String escape(String value) {
        Objects.requireNonNull(
                value,
                "value cannot be null");

        boolean requiresQuotes =
                value.contains(",")
                || value.contains("\"")
                || value.contains("\n")
                || value.contains("\r");

        if (!requiresQuotes) {
            return value;
        }

        return "\""
                + value.replace("\"", "\"\"")
                + "\"";
    }
}