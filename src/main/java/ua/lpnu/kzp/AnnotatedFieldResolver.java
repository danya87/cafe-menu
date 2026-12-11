package ua.lpnu.kzp;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Знаходить поля, позначені {@link CsvColumn}.
 * Підтримує режим із кешем та без кешу.
 */
public final class AnnotatedFieldResolver {

    private final Map<Class<?>, List<Field>> cache =
            new ConcurrentHashMap<>();

    /**
     * Повертає анотовані поля з кешуванням.
     *
     * @param type клас
     * @return детерміновано відсортовані поля
     * @throws DataStorageException якщо поля недоступні
     */
    public List<Field> resolve(Class<?> type)
            throws DataStorageException {

        Objects.requireNonNull(
                type,
                "type cannot be null");

        try {
            return cache.computeIfAbsent(
                    type,
                    key -> {
                        try {
                            return resolveWithoutCache(key);
                        } catch (DataStorageException exception) {
                            throw new FieldResolutionRuntimeException(
                                    exception);
                        }
                    });

        } catch (FieldResolutionRuntimeException exception) {
            throw exception.getCauseException();
        }
    }

    /**
     * Повертає анотовані поля без використання кешу.
     *
     * @param type клас
     * @return детерміновано відсортовані поля
     * @throws DataStorageException якщо поля недоступні
     */
    public List<Field> resolveWithoutCache(Class<?> type)
            throws DataStorageException {

        Objects.requireNonNull(
                type,
                "type cannot be null");

        List<Field> fields =
                Arrays.stream(type.getDeclaredFields())
                        .filter(field ->
                                field.isAnnotationPresent(
                                        CsvColumn.class))
                        .sorted(
                                Comparator.comparing(
                                        Field::getName))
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

        return fields;
    }

    /**
     * Очищає кеш.
     */
    public void clearCache() {
        cache.clear();
    }

    /**
     * Повертає кількість класів у кеші.
     *
     * @return розмір кешу
     */
    public int cacheSize() {
        return cache.size();
    }

    private static final class FieldResolutionRuntimeException
            extends RuntimeException {

        private final DataStorageException causeException;

        private FieldResolutionRuntimeException(
                DataStorageException cause) {

            super(cause);
            this.causeException = cause;
        }

        private DataStorageException getCauseException() {
            return causeException;
        }
    }
}