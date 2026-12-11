package ua.lpnu.kzp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.lang.reflect.Field;
import java.util.Map;

import org.junit.jupiter.api.Test;

/**
 * Тести MenuItemRecord та CsvColumn.
 */
class MenuItemRecordTest {

    @Test
    void constructorCreatesValidRecord() {
        MenuItemRecord item = new MenuItemRecord(
                "Борщ український",
                MenuCategory.MAIN_DISH,
                145.50,
                350,
                25);

        assertEquals("Борщ український", item.name());
        assertEquals(MenuCategory.MAIN_DISH, item.category());
        assertEquals(145.50, item.price(), 0.001);
        assertEquals(350, item.weightGrams());
        assertEquals(25, item.preparationMinutes());
    }

    @Test
    void constructorRejectsBlankName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new MenuItemRecord(
                        "   ",
                        MenuCategory.DRINK,
                        75.00,
                        250,
                        7));
    }

    @Test
    void constructorRejectsNullCategory() {
        assertThrows(
                NullPointerException.class,
                () -> new MenuItemRecord(
                        "Капучино",
                        null,
                        75.00,
                        250,
                        7));
    }

    @Test
    void constructorRejectsNegativePrice() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new MenuItemRecord(
                        "Капучино",
                        MenuCategory.DRINK,
                        -1.0,
                        250,
                        7));
    }

    @Test
    void constructorRejectsNonFinitePrice() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new MenuItemRecord(
                        "Капучино",
                        MenuCategory.DRINK,
                        Double.NaN,
                        250,
                        7));

        assertThrows(
                IllegalArgumentException.class,
                () -> new MenuItemRecord(
                        "Капучино",
                        MenuCategory.DRINK,
                        Double.POSITIVE_INFINITY,
                        250,
                        7));
    }

    @Test
    void constructorRejectsNegativeWeight() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new MenuItemRecord(
                        "Сирники",
                        MenuCategory.DESSERT,
                        120.00,
                        -1,
                        15));
    }

    @Test
    void constructorRejectsNegativePreparationTime() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new MenuItemRecord(
                        "Салат",
                        MenuCategory.APPETIZER,
                        95.00,
                        180,
                        -1));
    }

    @Test
    void csvColumnAnnotationsAreAvailableAtRuntime()
            throws NoSuchFieldException {

        Map<String, String> expected = Map.of(
                "name", "назва",
                "category", "категорія",
                "price", "ціна",
                "weightGrams", "вага",
                "preparationMinutes", "час готування");

        for (Map.Entry<String, String> entry : expected.entrySet()) {
            Field field =
                    MenuItemRecord.class.getDeclaredField(
                            entry.getKey());

            CsvColumn annotation =
                    field.getAnnotation(CsvColumn.class);

            assertNotNull(annotation);

            assertEquals(
                    entry.getValue(),
                    annotation.value());
        }
    }

    @Test
    void menuCategoryUsesExpectedCsvText() {
        assertEquals(
                "Основні страви",
                MenuCategory.MAIN_DISH.toString());

        assertEquals(
                "Напої",
                MenuCategory.DRINK.toString());

        assertEquals(
                "Десерти",
                MenuCategory.DESSERT.toString());

        assertEquals(
                "Закуски",
                MenuCategory.APPETIZER.toString());
    }

    @Test
    void equalRecordsAreEqual() {
        MenuItemRecord first = new MenuItemRecord(
                "Борщ",
                MenuCategory.MAIN_DISH,
                145.50,
                350,
                25);

        MenuItemRecord second = new MenuItemRecord(
                "Борщ",
                MenuCategory.MAIN_DISH,
                145.50,
                350,
                25);

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }
}