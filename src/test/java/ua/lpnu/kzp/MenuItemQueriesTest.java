package ua.lpnu.kzp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

/**
 * Тести Stream API запитів для MenuItem.
 */
class MenuItemQueriesTest {

    private final List<MenuItem> items = List.of(
            new Dish(
                    "Борщ",
                    "Основні страви",
                    145.50,
                    350,
                    25),
            new Drink(
                    "Капучино",
                    "Напої",
                    75.00,
                    250,
                    7),
            new Dessert(
                    "Сирники",
                    "Десерти",
                    120.00,
                    220,
                    15),
            new Dish(
                    "Салат",
                    "Закуски",
                    95.00,
                    180,
                    20));

    @Test
    void filterByPrepTimeReturnsItemsUpToTwentyMinutes() {
        List<MenuItem> result =
                MenuItemQueries.filterByPrepTime(items);

        assertEquals(
                List.of("Капучино", "Сирники", "Салат"),
                result.stream()
                        .map(MenuItem::getName)
                        .toList());
    }

    @Test
    void filterByPrepTimeIncludesBoundaryTwenty() {
        List<MenuItem> result =
                MenuItemQueries.filterByPrepTime(items);

        assertEquals(
                true,
                result.stream()
                        .anyMatch(item ->
                                item.getName().equals("Салат")));
    }

    @Test
    void namesReturnsAllNames() {
        assertEquals(
                List.of(
                        "Борщ",
                        "Капучино",
                        "Сирники",
                        "Салат"),
                MenuItemQueries.names(items));
    }

    @Test
    void averagePriceByCategoryCalculatesAverages() {
        Map<String, Double> result =
                MenuItemQueries.averagePriceByCategory(items);

        assertEquals(145.50,
                result.get("Основні страви"),
                0.001);

        assertEquals(75.00,
                result.get("Напої"),
                0.001);

        assertEquals(120.00,
                result.get("Десерти"),
                0.001);

        assertEquals(95.00,
                result.get("Закуски"),
                0.001);
    }

    @Test
    void queriesHandleEmptyList() {
        assertEquals(
                List.of(),
                MenuItemQueries.filterByPrepTime(List.of()));

        assertEquals(
                List.of(),
                MenuItemQueries.names(List.of()));

        assertEquals(
                Map.of(),
                MenuItemQueries.averagePriceByCategory(List.of()));
    }

    @Test
    void queriesRejectNullList() {
        assertThrows(
                NullPointerException.class,
                () -> MenuItemQueries.filterByPrepTime(null));

        assertThrows(
                NullPointerException.class,
                () -> MenuItemQueries.names(null));

        assertThrows(
                NullPointerException.class,
                () -> MenuItemQueries.averagePriceByCategory(null));
    }
}