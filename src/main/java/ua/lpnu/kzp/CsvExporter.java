package ua.lpnu.kzp;

import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

/**
 * Універсальний CSV-експортер.
 *
 * @param <T> тип об'єктів
 */
public final class CsvExporter<T>
        implements Exporter<T> {

    private final Class<T> type;
    private final AnnotatedFieldResolver fieldResolver;

    /**
     * Створює CSV-експортер.
     *
     * @param type клас об'єктів
     * @throws DataStorageException якщо CSV-поля відсутні
     */
    public CsvExporter(Class<T> type)
            throws DataStorageException {

        this(
                type,
                new AnnotatedFieldResolver());
    }

    /**
     * Створює CSV-експортер із заданим resolver.
     *
     * @param type клас
     * @param fieldResolver resolver анотованих полів
     * @throws DataStorageException якщо поля недоступні
     */
    public CsvExporter(
            Class<T> type,
            AnnotatedFieldResolver fieldResolver)
            throws DataStorageException {

        this.type = Objects.requireNonNull(
                type,
                "type cannot be null");

        this.fieldResolver =
                Objects.requireNonNull(
                        fieldResolver,
                        "fieldResolver cannot be null");

        this.fieldResolver.resolve(type);
    }

    /**
     * Формує CSV-заголовок.
     *
     * @return заголовок
     * @throws DataStorageException якщо поля недоступні
     */
    public String header()
            throws DataStorageException {

        return fieldResolver.resolve(type)
                .stream()
                .map(field ->
                        field.getAnnotation(
                                CsvColumn.class).value())
                .map(CsvExporter::escape)
                .reduce(
                        (left, right) ->
                                left + "," + right)
                .orElse("");
    }

    /**
     * Перетворює список у CSV.
     *
     * @param items записи
     * @return CSV
     * @throws DataStorageException якщо експорт неможливий
     */
    public String toCsv(List<? extends T> items)
            throws DataStorageException {

        return export(items);
    }

    @Override
    public String export(List<? extends T> items)
            throws DataStorageException {

        Objects.requireNonNull(
                items,
                "items cannot be null");

        StringBuilder result =
                new StringBuilder();

        result.append(header());

        for (T item : items) {
            Objects.requireNonNull(
                    item,
                    "CSV item cannot be null");

            result.append(
                    System.lineSeparator());

            result.append(
                    toRow(item));
        }

        return result.toString();
    }

    @Override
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
                    export(items),
                    StandardCharsets.UTF_8);

        } catch (DataStorageException exception) {
            throw exception;

        } catch (Exception exception) {
            throw new DataStorageException(
                    "Cannot write CSV file: "
                            + path,
                    exception);
        }
    }

    private String toRow(T item)
            throws DataStorageException {

        List<Field> fields =
                fieldResolver.resolve(type);

        StringBuilder row =
                new StringBuilder();

        for (int index = 0;
                index < fields.size();
                index++) {

            if (index > 0) {
                row.append(',');
            }

            Field field =
                    fields.get(index);

            try {
                Object value =
                        field.get(item);

                row.append(
                        escape(
                                value == null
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
     * Екранує CSV-значення.
     *
     * @param value значення
     * @return escaped значення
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
                + value.replace(
                        "\"",
                        "\"\"")
                + "\"";
    }
}