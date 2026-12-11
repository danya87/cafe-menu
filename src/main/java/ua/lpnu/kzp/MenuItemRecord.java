package ua.lpnu.kzp;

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

    private static String validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "name cannot be null or blank");
        }

        return name;
    }
}