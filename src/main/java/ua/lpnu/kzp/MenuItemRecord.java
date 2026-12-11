package ua.lpnu.kzp;

import java.util.List;
import java.util.Objects;

/**
 * Незмінне представлення позиції меню для збереження та CSV-обміну.
 *
 * @param name назва
 * @param category категорія
 * @param price ціна
 * @param weightGrams вага у грамах
 * @param preparationMinutes час приготування у хвилинах
 */
public record MenuItemRecord(

        @CsvColumn("назва")
        String name,

        @CsvColumn("категорія")
        MenuCategory category,

        @CsvColumn("ціна")
        double price,

        @CsvColumn("вага")
        int weightGrams,

        @CsvColumn("час готування")
        int preparationMinutes) {

    /**
     * Створює та перевіряє запис меню.
     */
    public MenuItemRecord {
        name = validateName(name);

        category = Objects.requireNonNull(
                category,
                "category cannot be null");

        if (!Double.isFinite(price)) {
            throw new IllegalArgumentException(
                    "price must be finite");
        }

        if (price < 0) {
            throw new IllegalArgumentException(
                    "price cannot be negative");
        }

        if (weightGrams < 0) {
            throw new IllegalArgumentException(
                    "weightGrams cannot be negative");
        }

        if (preparationMinutes < 0) {
            throw new IllegalArgumentException(
                    "preparationMinutes cannot be negative");
        }
    }

    /**
     * Створює запис із CSV-полів у порядку,
     * який формує CsvExporter.
     *
     * @param fields поля CSV
     * @return відновлений запис
     * @throws DataStorageException якщо дані некоректні
     */
    public static MenuItemRecord fromFields(List<String> fields)
            throws DataStorageException {

        Objects.requireNonNull(
                fields,
                "fields cannot be null");

        if (fields.size() != 5) {
            throw new DataStorageException(
                    "Expected 5 CSV fields, got "
                            + fields.size());
        }

        try {
            MenuCategory category =
                    MenuCategory.fromDisplayName(
                            fields.get(0));

            String name = fields.get(1);

            int preparationMinutes =
                    Integer.parseInt(
                            fields.get(2));

            double price =
                    Double.parseDouble(
                            fields.get(3));

            int weightGrams =
                    Integer.parseInt(
                            fields.get(4));

            return new MenuItemRecord(
                    name,
                    category,
                    price,
                    weightGrams,
                    preparationMinutes);

        } catch (NumberFormatException exception) {
            throw new DataStorageException(
                    "Invalid numeric value in MenuItemRecord",
                    exception);

        } catch (IllegalArgumentException exception) {
            throw new DataStorageException(
                    "Invalid MenuItemRecord value",
                    exception);
        }
    }

    /**
     * Створює запис з одного CSV-рядка.
     *
     * @param csvRecord CSV-запис
     * @return відновлений запис
     * @throws DataStorageException якщо CSV некоректний
     */
    public static MenuItemRecord fromCsv(String csvRecord)
            throws DataStorageException {

        return fromFields(
                CsvParser.parseRecord(csvRecord));
    }

    private static String validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "name cannot be null or blank");
        }

        return name;
    }
}