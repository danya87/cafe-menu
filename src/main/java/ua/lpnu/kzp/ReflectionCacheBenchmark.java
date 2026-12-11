package ua.lpnu.kzp;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Простий benchmark отримання reflection-полів
 * без кешу та з кешем.
 */
public final class ReflectionCacheBenchmark {

    private static final int ITEM_COUNT = 5_000;
    private static final int ITERATIONS = 10;

    private ReflectionCacheBenchmark() {
    }

    /**
     * Запускає benchmark.
     *
     * @return результат вимірювання
     * @throws DataStorageException якщо reflection завершився помилкою
     */
    public static BenchmarkResult run()
            throws DataStorageException {

        List<MenuItemRecord> items =
                createItems();

        AnnotatedFieldResolver resolver =
                new AnnotatedFieldResolver();

        // Невеликий прогрів JVM.
        for (int iteration = 0;
                iteration < 3;
                iteration++) {

            exportWithoutCache(
                    items,
                    resolver);

            exportWithCache(
                    items,
                    resolver);
        }

        long uncachedStart =
                System.nanoTime();

        for (int iteration = 0;
                iteration < ITERATIONS;
                iteration++) {

            exportWithoutCache(
                    items,
                    resolver);
        }

        long uncachedEnd =
                System.nanoTime();

        resolver.clearCache();

        long cachedStart =
                System.nanoTime();

        for (int iteration = 0;
                iteration < ITERATIONS;
                iteration++) {

            exportWithCache(
                    items,
                    resolver);
        }

        long cachedEnd =
                System.nanoTime();

        double uncachedMilliseconds =
                (uncachedEnd - uncachedStart)
                        / 1_000_000.0;

        double cachedMilliseconds =
                (cachedEnd - cachedStart)
                        / 1_000_000.0;

        return new BenchmarkResult(
                ITEM_COUNT,
                ITERATIONS,
                uncachedMilliseconds,
                cachedMilliseconds);
    }

    private static void exportWithoutCache(
            List<MenuItemRecord> items,
            AnnotatedFieldResolver resolver)
            throws DataStorageException {

        for (MenuItemRecord item : items) {
            List<Field> fields =
                    resolver.resolveWithoutCache(
                            MenuItemRecord.class);

            readFields(item, fields);
        }
    }

    private static void exportWithCache(
            List<MenuItemRecord> items,
            AnnotatedFieldResolver resolver)
            throws DataStorageException {

        for (MenuItemRecord item : items) {
            List<Field> fields =
                    resolver.resolve(
                            MenuItemRecord.class);

            readFields(item, fields);
        }
    }

    private static void readFields(
            MenuItemRecord item,
            List<Field> fields)
            throws DataStorageException {

        for (Field field : fields) {
            try {
                Object value =
                        field.get(item);

                if (value == null) {
                    throw new IllegalStateException(
                            "Unexpected null value");
                }

            } catch (IllegalAccessException exception) {
                throw new DataStorageException(
                        "Cannot read field: "
                                + field.getName(),
                        exception);
            }
        }
    }

    private static List<MenuItemRecord> createItems() {
        List<MenuItemRecord> items =
                new ArrayList<>(ITEM_COUNT);

        for (int index = 0;
                index < ITEM_COUNT;
                index++) {

            items.add(
                    new MenuItemRecord(
                            "Item " + index,
                            MenuCategory.MAIN_DISH,
                            50.0 + index,
                            100 + index,
                            5 + index));
        }

        return List.copyOf(items);
    }

    /**
     * Результат benchmark.
     *
     * @param itemCount кількість записів
     * @param iterations кількість ітерацій
     * @param uncachedMilliseconds час без кешу
     * @param cachedMilliseconds час з кешем
     */
    public record BenchmarkResult(
            int itemCount,
            int iterations,
            double uncachedMilliseconds,
            double cachedMilliseconds) {
    }
}