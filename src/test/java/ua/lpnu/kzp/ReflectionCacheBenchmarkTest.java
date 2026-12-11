package ua.lpnu.kzp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Тести benchmark кешування reflection-полів.
 */
class ReflectionCacheBenchmarkTest {

    @Test
    void benchmarkProducesValidMeasurements()
            throws Exception {

        ReflectionCacheBenchmark.BenchmarkResult result =
                ReflectionCacheBenchmark.run();

        assertEquals(
                5_000,
                result.itemCount());

        assertEquals(
                10,
                result.iterations());

        assertTrue(
                result.uncachedMilliseconds() >= 0);

        assertTrue(
                result.cachedMilliseconds() >= 0);
    }
}