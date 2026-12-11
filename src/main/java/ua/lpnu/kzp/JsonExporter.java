package ua.lpnu.kzp;

import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

/**
 * Універсальний JSON-експортер для об'єктів,
 * поля яких позначені {@link CsvColumn}.
 *
 * @param <T> тип об'єктів
 */
public final class JsonExporter<T>
        implements Exporter<T> {

    private final Class<T> type;
    private final AnnotatedFieldResolver fieldResolver;

    /**
     * Створює JSON-експортер.
     *
     * @param type клас об'єктів
     * @throws DataStorageException якщо поля недоступні
     */
    public JsonExporter(Class<T> type)
            throws DataStorageException {

        this(
                type,
                new AnnotatedFieldResolver());
    }

    /**
     * Створює JSON-експортер із заданим resolver.
     *
     * @param type клас
     * @param fieldResolver resolver полів
     * @throws DataStorageException якщо поля недоступні
     */
    public JsonExporter(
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

    @Override
    public String export(List<? extends T> items)
            throws DataStorageException {

        Objects.requireNonNull(
                items,
                "items cannot be null");

        StringBuilder json =
                new StringBuilder();

        json.append("[");

        for (int index = 0;
                index < items.size();
                index++) {

            if (index > 0) {
                json.append(",");
            }

            json.append(
                    System.lineSeparator());

            json.append("  ");

            json.append(
                    toJsonObject(
                            Objects.requireNonNull(
                                    items.get(index),
                                    "JSON item cannot be null")));
        }

        if (!items.isEmpty()) {
            json.append(
                    System.lineSeparator());
        }

        json.append("]");

        return json.toString();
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
                    "Cannot write JSON file: "
                            + path,
                    exception);
        }
    }

    private String toJsonObject(T item)
            throws DataStorageException {

        List<Field> fields =
                fieldResolver.resolve(type);

        StringBuilder json =
                new StringBuilder();

        json.append("{");

        for (int index = 0;
                index < fields.size();
                index++) {

            if (index > 0) {
                json.append(",");
            }

            Field field =
                    fields.get(index);

            CsvColumn column =
                    field.getAnnotation(
                            CsvColumn.class);

            json.append("\"")
                    .append(
                            escapeJson(
                                    column.value()))
                    .append("\":");

            try {
                Object value =
                        field.get(item);

                appendValue(
                        json,
                        value);

            } catch (IllegalAccessException exception) {
                throw new DataStorageException(
                        "Cannot read field: "
                                + field.getName(),
                        exception);
            }
        }

        json.append("}");

        return json.toString();
    }

    private static void appendValue(
            StringBuilder json,
            Object value) {

        if (value == null) {
            json.append("null");
            return;
        }

        if (value instanceof Number
                || value instanceof Boolean) {

            json.append(value);
            return;
        }

        json.append("\"")
                .append(
                        escapeJson(
                                value.toString()))
                .append("\"");
    }

    /**
     * Екранує спеціальні символи JSON.
     *
     * @param value текст
     * @return escaped JSON-текст
     */
    static String escapeJson(String value) {
        Objects.requireNonNull(
                value,
                "value cannot be null");

        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\r", "\\r")
                .replace("\n", "\\n")
                .replace("\t", "\\t");
    }
}