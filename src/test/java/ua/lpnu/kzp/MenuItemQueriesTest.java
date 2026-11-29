package ua.lpnu.kzp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Optional;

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

        assertTrue(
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

        assertEquals(
                145.50,
                result.get("Основні страви"),
                0.001);

        assertEquals(
                75.00,
                result.get("Напої"),
                0.001);

        assertEquals(
                120.00,
                result.get("Десерти"),
                0.001);

        assertEquals(
                95.00,
                result.get("Закуски"),
                0.001);
    }

    @Test
    void groupingCalculatesAverageForMultipleItemsInSameCategory() {
        List<MenuItem> data = List.of(
                new Dish(
                        "Борщ",
                        "Основні страви",
                        100.00,
                        350,
                        25),
                new Dish(
                        "Вареники",
                        "Основні страви",
                        200.00,
                        300,
                        20));

        Map<String, Double> result =
                MenuItemQueries.averagePriceByCategory(data);

        assertEquals(
                150.00,
                result.get("Основні страви"),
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

    @Test
    void priceStatisticsCalculatesCorrectValues() {
        DoubleSummaryStatistics statistics =
                MenuItemQueries.priceStatistics(items);

        assertEquals(4, statistics.getCount());
        assertEquals(435.50, statistics.getSum(), 0.001);
        assertEquals(75.00, statistics.getMin(), 0.001);
        assertEquals(145.50, statistics.getMax(), 0.001);
        assertEquals(108.875, statistics.getAverage(), 0.001);
    }

    @Test
    void priceStatisticsHandlesEmptyList() {
        DoubleSummaryStatistics statistics =
                MenuItemQueries.priceStatistics(List.of());

        assertEquals(0, statistics.getCount());
        assertEquals(0.0, statistics.getSum(), 0.001);
        assertEquals(0.0, statistics.getAverage(), 0.001);

        assertEquals(
                Double.POSITIVE_INFINITY,
                statistics.getMin());

        assertEquals(
                Double.NEGATIVE_INFINITY,
                statistics.getMax());
    }

    @Test
    void topByPriceOrdersByPriceDescending() {
        List<MenuItem> result =
                MenuItemQueries.topByPrice(items, 3);

        assertEquals(
                List.of(
                        "Борщ",
                        "Сирники",
                        "Салат"),
                result.stream()
                        .map(MenuItem::getName)
                        .toList());
    }

    @Test
    void topByPriceUsesPrepTimeAsSecondCriterion() {
        List<MenuItem> data = List.of(
                new Dish(
                        "Повільна страва",
                        "Основні страви",
                        100.00,
                        300,
                        30),
                new Dish(
                        "Швидка страва",
                        "Основні страви",
                        100.00,
                        250,
                        10),
                new Drink(
                        "Напій",
                        "Напої",
                        80.00,
                        200,
                        5));

        List<MenuItem> result =
                MenuItemQueries.topByPrice(data, 3);

        assertEquals(
                List.of(
                        "Швидка страва",
                        "Повільна страва",
                        "Напій"),
                result.stream()
                        .map(MenuItem::getName)
                        .toList());
    }

    @Test
    void topByPriceWithZeroReturnsEmptyList() {
        assertEquals(
                List.of(),
                MenuItemQueries.topByPrice(items, 0));
    }

    @Test
    void topByPriceWithLimitGreaterThanSizeReturnsAllItems() {
        List<MenuItem> result =
                MenuItemQueries.topByPrice(items, 100);

        assertEquals(4, result.size());
    }

    @Test
    void topByPriceRejectsNegativeLimit() {
        assertThrows(
                IllegalArgumentException.class,
                () -> MenuItemQueries.topByPrice(items, -1));
    }

    @Test
    void findByNameReturnsExistingItem() {
        Optional<MenuItem> result =
                MenuItemQueries.findByName(
                        items,
                        "Капучино");

        assertTrue(result.isPresent());
        assertEquals(
                "Капучино",
                result.orElseThrow().getName());
    }

    @Test
    void findByNameReturnsEmptyWhenItemDoesNotExist() {
        Optional<MenuItem> result =
                MenuItemQueries.findByName(
                        items,
                        "Піца");

        assertTrue(result.isEmpty());
    }

    @Test
    void findByNameReturnsFirstDuplicate() {
        MenuItem first = new Drink(
                "Кава",
                "Напої",
                50.00,
                200,
                5);

        MenuItem second = new Drink(
                "Кава",
                "Напої",
                80.00,
                250,
                7);

        Optional<MenuItem> result =
                MenuItemQueries.findByName(
                        List.of(first, second),
                        "Кава");

        assertTrue(result.isPresent());
        assertEquals(first, result.orElseThrow());
    }

    @Test
    void findByNameRejectsNullName() {
        assertThrows(
                NullPointerException.class,
                () -> MenuItemQueries.findByName(
                        items,
                        null));
    }

    @Test
    void levelTwoQueriesRejectNullList() {
        assertThrows(
                NullPointerException.class,
                () -> MenuItemQueries.priceStatistics(null));

        assertThrows(
                NullPointerException.class,
                () -> MenuItemQueries.topByPrice(null, 5));

        assertThrows(
                NullPointerException.class,
                () -> MenuItemQueries.findByName(
                        null,
                        "Борщ"));
    }

    @Test
    void nestedGroupingCalculatesAveragePriceByCategoryAndKind() {
        List<MenuItem> data = List.of(
                new Dish(
                        "Борщ",
                        "Основні страви",
                        100.00,
                        350,
                        25),
                new Dish(
                        "Вареники",
                        "Основні страви",
                        200.00,
                        300,
                        20),
                new Drink(
                        "Капучино",
                        "Напої",
                        80.00,
                        250,
                        7),
                new Drink(
                        "Лате",
                        "Напої",
                        120.00,
                        300,
                        8),
                new Dessert(
                        "Сирники",
                        "Десерти",
                        90.00,
                        220,
                        15));

        Map<String, Map<MenuKind, Double>> result =
                MenuItemQueries.averagePriceByCategoryAndKind(data);

        assertEquals(
                150.00,
                result.get("Основні страви")
                        .get(MenuKind.DISH),
                0.001);

        assertEquals(
                100.00,
                result.get("Напої")
                        .get(MenuKind.DRINK),
                0.001);

        assertEquals(
                90.00,
                result.get("Десерти")
                        .get(MenuKind.DESSERT),
                0.001);
    }

    @Test
    void streamQueriesDoNotMutateInputList() {
        List<MenuItem> original = List.copyOf(items);

        MenuItemQueries.filterByPrepTime(items);
        MenuItemQueries.names(items);
        MenuItemQueries.averagePriceByCategory(items);
        MenuItemQueries.priceStatistics(items);
        MenuItemQueries.topByPrice(items, 3);
        MenuItemQueries.findByName(items, "Капучино");
        MenuItemQueries.averagePriceByCategoryAndKind(items);

        assertEquals(original, items);
    }
}