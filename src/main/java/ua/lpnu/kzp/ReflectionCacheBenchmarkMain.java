package ua.lpnu.kzp;

import java.util.Locale;

/**
 * Запуск benchmark кешування reflection-полів.
 */
public final class ReflectionCacheBenchmarkMain {

    private ReflectionCacheBenchmarkMain() {
    }

    /**
     * Точка входу benchmark.
     *
     * @param args аргументи не використовуються
     * @throws DataStorageException якщо benchmark завершився помилкою
     */
    public static void main(String[] args)
            throws DataStorageException {

        ReflectionCacheBenchmark.BenchmarkResult result =
                ReflectionCacheBenchmark.run();

        System.out.printf(
                Locale.ROOT,
                "Records: %d%n",
                result.itemCount());

        System.out.printf(
                Locale.ROOT,
                "Iterations: %d%n",
                result.iterations());

        System.out.printf(
                Locale.ROOT,
                "Without cache: %.3f ms%n",
                result.uncachedMilliseconds());

        System.out.printf(
                Locale.ROOT,
                "With cache: %.3f ms%n",
                result.cachedMilliseconds());
    }
}