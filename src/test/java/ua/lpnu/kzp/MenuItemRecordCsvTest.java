package ua.lpnu.kzp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * Тести CSV-імпорту та round-trip для MenuItemRecord.
 */
class MenuItemRecordCsvTest {

    @Test
    void fromFieldsRestoresRecord()
            throws Exception {

        MenuItemRecord item =
                MenuItemRecord.fromFields(
                        List.of(
                                "Основні страви",
                                "Борщ український",
                                "25",
                                "145.5",
                                "350"));

        assertEquals(
                new MenuItemRecord(
                        "Борщ український",
                        MenuCategory.MAIN_DISH,
                        145.5,
                        350,
                        25),
                item);
    }

    @Test
    void fromCsvRestoresQuotedName()
            throws Exception {

        MenuItemRecord item =
                MenuItemRecord.fromCsv(
                        "Закуски,"
                                + "\"Салат, класичний\","
                                + "10,95.0,180");

        assertEquals(
                "Салат, класичний",
                item.name());

        assertEquals(
                MenuCategory.APPETIZER,
                item.category());

        assertEquals(
                95.0,
                item.price(),
                0.001);
    }

    @Test
    void fromFieldsRejectsWrongFieldCount() {

        DataStorageException exception =
                assertThrows(
                        DataStorageException.class,
                        () -> MenuItemRecord.fromFields(
                                List.of(
                                        "Напої",
                                        "Капучино")));

        assertTrue(
                exception.getMessage()
                        .contains("Expected 5 CSV fields"));
    }

    @Test
    void fromFieldsPreservesNumericCause() {

        DataStorageException exception =
                assertThrows(
                        DataStorageException.class,
                        () -> MenuItemRecord.fromFields(
                                List.of(
                                        "Напої",
                                        "Капучино",
                                        "seven",
                                        "75.0",
                                        "250")));

        assertInstanceOf(
                NumberFormatException.class,
                exception.getCause());
    }

    @Test
    void fromFieldsPreservesInvalidCategoryCause() {

        DataStorageException exception =
                assertThrows(
                        DataStorageException.class,
                        () -> MenuItemRecord.fromFields(
                                List.of(
                                        "Невідома категорія",
                                        "Капучино",
                                        "7",
                                        "75.0",
                                        "250")));

        assertInstanceOf(
                IllegalArgumentException.class,
                exception.getCause());
    }

    @Test
    void fromFieldsPreservesValidationCause() {

        DataStorageException exception =
                assertThrows(
                        DataStorageException.class,
                        () -> MenuItemRecord.fromFields(
                                List.of(
                                        "Напої",
                                        "",
                                        "7",
                                        "75.0",
                                        "250")));

        assertInstanceOf(
                IllegalArgumentException.class,
                exception.getCause());
    }

    @Test
    void roundTripRestoresEqualObjects()
            throws Exception {

        List<MenuItemRecord> original = List.of(
                new MenuItemRecord(
                        "Борщ український",
                        MenuCategory.MAIN_DISH,
                        145.50,
                        350,
                        25),

                new MenuItemRecord(
                        "Капучино",
                        MenuCategory.DRINK,
                        75.00,
                        250,
                        7),

                new MenuItemRecord(
                        "Сирники",
                        MenuCategory.DESSERT,
                        120.00,
                        220,
                        15),

                new MenuItemRecord(
                        "Салат \"Цезар\", класичний",
                        MenuCategory.APPETIZER,
                        135.00,
                        200,
                        12),

                new MenuItemRecord(
                        "Лимонад",
                        MenuCategory.DRINK,
                        60.00,
                        400,
                        5));

        CsvExporter<MenuItemRecord> exporter =
                new CsvExporter<>(MenuItemRecord.class);

        String csv =
                exporter.toCsv(original);

        List<List<String>> rows =
                CsvParser.parseDocument(csv);

        List<MenuItemRecord> restored =
                new ArrayList<>();

        for (int index = 1;
                index < rows.size();
                index++) {

            restored.add(
                    MenuItemRecord.fromFields(
                            rows.get(index)));
        }

        assertEquals(original, restored);
    }

    @Test
    void roundTripPreservesNameKeyAndOrder()
            throws Exception {

        List<MenuItemRecord> original = List.of(
                new MenuItemRecord(
                        "Капучино",
                        MenuCategory.DRINK,
                        75.00,
                        250,
                        7),

                new MenuItemRecord(
                        "Сирники",
                        MenuCategory.DESSERT,
                        120.00,
                        220,
                        15),

                new MenuItemRecord(
                        "Лимонад",
                        MenuCategory.DRINK,
                        60.00,
                        400,
                        5));

        CsvExporter<MenuItemRecord> exporter =
                new CsvExporter<>(MenuItemRecord.class);

        List<List<String>> rows =
                CsvParser.parseDocument(
                        exporter.toCsv(original));

        List<MenuItemRecord> restored =
                new ArrayList<>();

        for (int index = 1;
                index < rows.size();
                index++) {

            restored.add(
                    MenuItemRecord.fromFields(
                            rows.get(index)));
        }

        assertEquals(
                List.of(
                        "Капучино",
                        "Сирники",
                        "Лимонад"),
                restored.stream()
                        .map(MenuItemRecord::name)
                        .toList());
    }
}