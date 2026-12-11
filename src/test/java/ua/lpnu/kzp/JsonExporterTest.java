package ua.lpnu.kzp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Тести універсального JSON-експортера.
 */
class JsonExporterTest {

    @TempDir
    Path tempDir;

    @Test
    void exportsEmptyList()
            throws Exception {

        JsonExporter<MenuItemRecord> exporter =
                new JsonExporter<>(
                        MenuItemRecord.class);

        assertEquals(
                "[]",
                exporter.export(
                        List.of()));
    }

    @Test
    void exportsMenuItemRecord()
            throws Exception {

        JsonExporter<MenuItemRecord> exporter =
                new JsonExporter<>(
                        MenuItemRecord.class);

        MenuItemRecord item =
                new MenuItemRecord(
                        "Капучино",
                        MenuCategory.DRINK,
                        75.0,
                        250,
                        7);

        String json =
                exporter.export(
                        List.of(item));

        assertTrue(
                json.contains(
                        "\"категорія\":\"Напої\""));

        assertTrue(
                json.contains(
                        "\"назва\":\"Капучино\""));

        assertTrue(
                json.contains(
                        "\"час готування\":7"));

        assertTrue(
                json.contains(
                        "\"ціна\":75.0"));

        assertTrue(
                json.contains(
                        "\"вага\":250"));
    }

    @Test
    void usesSameAnnotatedFieldOrderAsCsv()
            throws Exception {

        JsonExporter<MenuItemRecord> exporter =
                new JsonExporter<>(
                        MenuItemRecord.class);

        String json =
                exporter.export(
                        List.of(
                                new MenuItemRecord(
                                        "Капучино",
                                        MenuCategory.DRINK,
                                        75.0,
                                        250,
                                        7)));

        int category =
                json.indexOf("\"категорія\"");

        int name =
                json.indexOf("\"назва\"");

        int preparation =
                json.indexOf("\"час готування\"");

        int price =
                json.indexOf("\"ціна\"");

        int weight =
                json.indexOf("\"вага\"");

        assertTrue(category < name);
        assertTrue(name < preparation);
        assertTrue(preparation < price);
        assertTrue(price < weight);
    }

    @Test
    void escapesQuotesAndLineBreaks()
            throws Exception {

        JsonExporter<MenuItemRecord> exporter =
                new JsonExporter<>(
                        MenuItemRecord.class);

        MenuItemRecord item =
                new MenuItemRecord(
                        "Салат \"Цезар\"\nкласичний",
                        MenuCategory.APPETIZER,
                        135.0,
                        200,
                        12);

        String json =
                exporter.export(
                        List.of(item));

        assertTrue(
                json.contains(
                        "Салат \\\"Цезар\\\"\\nкласичний"));
    }

    @Test
    void writesUtf8JsonFile()
            throws Exception {

        JsonExporter<MenuItemRecord> exporter =
                new JsonExporter<>(
                        MenuItemRecord.class);

        Path output =
                tempDir.resolve(
                        "menu-items.json");

        exporter.write(
                output,
                List.of(
                        new MenuItemRecord(
                                "Сирники",
                                MenuCategory.DESSERT,
                                120.0,
                                220,
                                15)));

        String json =
                Files.readString(
                        output,
                        StandardCharsets.UTF_8);

        assertTrue(
                json.contains("Сирники"));

        assertTrue(
                json.contains("Десерти"));
    }

    @Test
    void csvAndJsonImplementSameExporterInterface()
            throws Exception {

        Exporter<MenuItemRecord> csv =
                new CsvExporter<>(
                        MenuItemRecord.class);

        Exporter<MenuItemRecord> json =
                new JsonExporter<>(
                        MenuItemRecord.class);

        List<MenuItemRecord> items =
                List.of(
                        new MenuItemRecord(
                                "Лимонад",
                                MenuCategory.DRINK,
                                60.0,
                                400,
                                5));

        assertTrue(
                csv.export(items)
                        .contains("Лимонад"));

        assertTrue(
                json.export(items)
                        .contains("Лимонад"));
    }
}