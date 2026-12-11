package ua.lpnu.kzp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * Тести CSV parser-а.
 */
class CsvParserTest {

    @Test
    void parsesSimpleRecord()
            throws Exception {

        assertEquals(
                List.of("Напої", "Капучино", "7", "75.0", "250"),
                CsvParser.parseRecord(
                        "Напої,Капучино,7,75.0,250"));
    }

    @Test
    void parsesQuotedComma()
            throws Exception {

        assertEquals(
                List.of(
                        "Закуски",
                        "Салат, класичний",
                        "10",
                        "95.0",
                        "180"),
                CsvParser.parseRecord(
                        "Закуски,\"Салат, класичний\",10,95.0,180"));
    }

    @Test
    void parsesEscapedQuotes()
            throws Exception {

        assertEquals(
                List.of(
                        "Закуски",
                        "Салат \"Цезар\"",
                        "15",
                        "120.0",
                        "200"),
                CsvParser.parseRecord(
                        "Закуски,\"Салат \"\"Цезар\"\"\",15,120.0,200"));
    }

    @Test
    void parsesMultilineField()
            throws Exception {

        String csv =
                "Десерти,\"Десерт\nфірмовий\",12,130.0,180";

        assertEquals(
                List.of(
                        "Десерти",
                        "Десерт\nфірмовий",
                        "12",
                        "130.0",
                        "180"),
                CsvParser.parseRecord(csv));
    }

    @Test
    void parsesLfDocument()
            throws Exception {

        String csv =
                "a,b\n"
                + "c,d\n"
                + "e,f";

        assertEquals(
                List.of(
                        List.of("a", "b"),
                        List.of("c", "d"),
                        List.of("e", "f")),
                CsvParser.parseDocument(csv));
    }

    @Test
    void parsesCrLfDocument()
            throws Exception {

        String csv =
                "a,b\r\n"
                + "c,d\r\n"
                + "e,f";

        assertEquals(
                List.of(
                        List.of("a", "b"),
                        List.of("c", "d"),
                        List.of("e", "f")),
                CsvParser.parseDocument(csv));
    }

    @Test
    void emptyDocumentReturnsEmptyList()
            throws Exception {

        assertEquals(
                List.of(),
                CsvParser.parseDocument(""));
    }

    @Test
    void rejectsUnclosedQuote() {
        assertThrows(
                DataStorageException.class,
                () -> CsvParser.parseDocument(
                        "Напої,\"Капучино"));
    }

    @Test
    void rejectsCharacterAfterClosingQuote() {
        assertThrows(
                DataStorageException.class,
                () -> CsvParser.parseDocument(
                        "\"Капучино\"x,75"));
    }
}