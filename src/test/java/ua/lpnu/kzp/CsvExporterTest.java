package ua.lpnu.kzp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Тести універсального CSV-експортера.
 */
class CsvExporterTest {

    @TempDir
    Path tempDir;

    @Test
    void headerUsesAnnotatedNamesInDeterministicOrder()
            throws Exception {

        CsvExporter<MenuItemRecord> exporter =
                new CsvExporter<>(MenuItemRecord.class);

        assertEquals(
                "категорія,назва,час готування,ціна,вага",
                exporter.header());
    }

    @Test
    void exportsMenuItemRecord()
            throws Exception {

        CsvExporter<MenuItemRecord> exporter =
                new CsvExporter<>(MenuItemRecord.class);

        MenuItemRecord item = new MenuItemRecord(
                "Борщ український",
                MenuCategory.MAIN_DISH,
                145.50,
                350,
                25);

        String csv = exporter.toCsv(List.of(item));

        String expected =
                "категорія,назва,час готування,ціна,вага"
                + System.lineSeparator()
                + "Основні страви,Борщ український,25,145.5,350";

        assertEquals(expected, csv);
    }

    @Test
    void escapesComma()
            throws Exception {

        CsvExporter<MenuItemRecord> exporter =
                new CsvExporter<>(MenuItemRecord.class);

        MenuItemRecord item = new MenuItemRecord(
                "Салат, класичний",
                MenuCategory.APPETIZER,
                95.00,
                180,
                10);

        String csv = exporter.toCsv(List.of(item));

        assertTrue(
                csv.contains("\"Салат, класичний\""));
    }

    @Test
    void escapesQuotes()
            throws Exception {

        CsvExporter<MenuItemRecord> exporter =
                new CsvExporter<>(MenuItemRecord.class);

        MenuItemRecord item = new MenuItemRecord(
                "Салат \"Цезар\"",
                MenuCategory.APPETIZER,
                120.00,
                200,
                15);

        String csv = exporter.toCsv(List.of(item));

        assertTrue(
                csv.contains(
                        "\"Салат \"\"Цезар\"\"\""));
    }

    @Test
    void escapesLineBreak()
            throws Exception {

        CsvExporter<MenuItemRecord> exporter =
                new CsvExporter<>(MenuItemRecord.class);

        MenuItemRecord item = new MenuItemRecord(
                "Десерт\nфірмовий",
                MenuCategory.DESSERT,
                130.00,
                180,
                12);

        String csv = exporter.toCsv(List.of(item));

        assertTrue(
                csv.contains(
                        "\"Десерт\nфірмовий\""));
    }

    @Test
    void emptyListProducesHeaderOnly()
            throws Exception {

        CsvExporter<MenuItemRecord> exporter =
                new CsvExporter<>(MenuItemRecord.class);

        assertEquals(
                "категорія,назва,час готування,ціна,вага",
                exporter.toCsv(List.of()));
    }

    @Test
    void writesUtf8File()
            throws Exception {

        CsvExporter<MenuItemRecord> exporter =
                new CsvExporter<>(MenuItemRecord.class);

        MenuItemRecord item = new MenuItemRecord(
                "Сирники",
                MenuCategory.DESSERT,
                120.00,
                220,
                15);

        Path output =
                tempDir.resolve("menu.csv");

        exporter.write(
                output,
                List.of(item));

        String content =
                Files.readString(
                        output,
                        StandardCharsets.UTF_8);

        assertTrue(content.contains("Сирники"));
        assertTrue(content.contains("Десерти"));
    }

    @Test
    void writeCreatesParentDirectories()
            throws Exception {

        CsvExporter<MenuItemRecord> exporter =
                new CsvExporter<>(MenuItemRecord.class);

        Path output =
                tempDir.resolve("nested")
                        .resolve("csv")
                        .resolve("menu.csv");

        exporter.write(
                output,
                List.of());

        assertTrue(Files.exists(output));
    }

    @Test
    void rejectsClassWithoutCsvColumns() {
        assertThrows(
                DataStorageException.class,
                () -> new CsvExporter<>(String.class));
    }

    @Test
    void rejectsNullItem()
            throws Exception {

        CsvExporter<MenuItemRecord> exporter =
                new CsvExporter<>(MenuItemRecord.class);

        assertThrows(
                NullPointerException.class,
                () -> exporter.toCsv(
                        java.util.Arrays.asList(
                                (MenuItemRecord) null)));
    }

    @Test
    void repositorySnapshotCanBeExportedToUtf8Csv()
            throws Exception {

        Repository<MenuItemRecord> repository =
                new Repository<>();

        repository.add(new MenuItemRecord(
                "Борщ український",
                MenuCategory.MAIN_DISH,
                145.50,
                350,
                25));

        repository.add(new MenuItemRecord(
                "Капучино",
                MenuCategory.DRINK,
                75.00,
                250,
                7));

        repository.add(new MenuItemRecord(
                "Сирники",
                MenuCategory.DESSERT,
                120.00,
                220,
                15));

        repository.add(new MenuItemRecord(
                "Салат \"Цезар\", класичний",
                MenuCategory.APPETIZER,
                135.00,
                200,
                12));

        repository.add(new MenuItemRecord(
                "Лимонад",
                MenuCategory.DRINK,
                60.00,
                400,
                5));

        CsvExporter<MenuItemRecord> exporter =
                new CsvExporter<>(MenuItemRecord.class);

        Path output =
                tempDir.resolve("menu-items.csv");

        exporter.write(
                output,
                repository.all());

        String csv = Files.readString(
                output,
                StandardCharsets.UTF_8);

        assertTrue(csv.startsWith(
                "категорія,назва,час готування,ціна,вага"));

        assertTrue(csv.contains("Борщ український"));
        assertTrue(csv.contains("Капучино"));
        assertTrue(csv.contains("Сирники"));
        assertTrue(csv.contains("Лимонад"));

        assertTrue(csv.contains(
                "\"Салат \"\"Цезар\"\", класичний\""));

        assertEquals(5, repository.all().size());
    }
}