package ua.lpnu.kzp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Тести файлового CSV-імпорту MenuItemRecord.
 */
class MenuItemCsvStorageTest {

    @TempDir
    Path tempDir;

    @Test
    void readsExportedFileAndRestoresEqualObjects()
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
                        "Салат \"Цезар\", класичний",
                        MenuCategory.APPETIZER,
                        135.00,
                        200,
                        12));

        Path path =
                tempDir.resolve("menu-items.csv");

        CsvExporter<MenuItemRecord> exporter =
                new CsvExporter<>(
                        MenuItemRecord.class);

        exporter.write(
                path,
                original);

        List<MenuItemRecord> restored =
                MenuItemCsvStorage.read(path);

        assertEquals(
                original,
                restored);
    }

    @Test
    void emptyFileReturnsEmptyList()
            throws Exception {

        assertEquals(
                List.of(),
                MenuItemCsvStorage.parse(""));
    }

    @Test
    void headerOnlyReturnsEmptyList()
            throws Exception {

        String csv =
                "категорія,назва,час готування,ціна,вага";

        assertEquals(
                List.of(),
                MenuItemCsvStorage.parse(csv));
    }

    @Test
    void rejectsWrongHeader() {

        String csv =
                "name,category,price,weight,time";

        assertThrows(
                DataStorageException.class,
                () -> MenuItemCsvStorage.parse(csv));
    }

    @Test
    void rejectsDamagedDataRow() {

        String csv =
                "категорія,назва,час готування,ціна,вага\n"
                + "Напої,Капучино,seven,75.0,250";

        assertThrows(
                DataStorageException.class,
                () -> MenuItemCsvStorage.parse(csv));
    }

    @Test
    void missingFilePreservesIOExceptionCause() {

        Path missing =
                tempDir.resolve(
                        "does-not-exist.csv");

        DataStorageException exception =
                assertThrows(
                        DataStorageException.class,
                        () -> MenuItemCsvStorage.read(
                                missing));

        assertInstanceOf(
                IOException.class,
                exception.getCause());
    }
}