package ua.lpnu.kzp;

import java.nio.file.Path;
import java.util.List;

/**
 * Спільний інтерфейс експорту об'єктів.
 *
 * @param <T> тип об'єктів
 */
public interface Exporter<T> {

    /**
     * Перетворює об'єкти у текстовий формат.
     *
     * @param items об'єкти
     * @return текстове представлення
     * @throws DataStorageException якщо експорт неможливий
     */
    String export(List<? extends T> items)
            throws DataStorageException;

    /**
     * Записує експортовані дані у файл.
     *
     * @param path шлях до файла
     * @param items об'єкти
     * @throws DataStorageException якщо запис неможливий
     */
    void write(
            Path path,
            List<? extends T> items)
            throws DataStorageException;
}