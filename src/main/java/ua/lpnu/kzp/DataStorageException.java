package ua.lpnu.kzp;

/**
 * Виняток для помилок збереження, читання,
 * CSV-обробки та reflection-операцій.
 */
public class DataStorageException extends Exception {

    /**
     * Створює виняток із повідомленням.
     *
     * @param message опис помилки
     */
    public DataStorageException(String message) {
        super(message);
    }

    /**
     * Створює виняток із повідомленням та початковою причиною.
     *
     * @param message опис помилки
     * @param cause початкова причина
     */
    public DataStorageException(
            String message,
            Throwable cause) {

        super(message, cause);
    }
}