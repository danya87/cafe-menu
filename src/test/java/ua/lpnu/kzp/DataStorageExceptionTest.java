package ua.lpnu.kzp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

/**
 * Тести власного винятку DataStorageException.
 */
class DataStorageExceptionTest {

    @Test
    void constructorStoresMessage() {
        DataStorageException exception =
                new DataStorageException("Помилка CSV");

        assertEquals(
                "Помилка CSV",
                exception.getMessage());
    }

    @Test
    void constructorStoresCause() {
        IllegalStateException cause =
                new IllegalStateException("Початкова помилка");

        DataStorageException exception =
                new DataStorageException(
                        "Не вдалося зберегти дані",
                        cause);

        assertEquals(
                "Не вдалося зберегти дані",
                exception.getMessage());

        assertSame(
                cause,
                exception.getCause());
    }
}