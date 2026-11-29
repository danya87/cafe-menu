package ua.lpnu.kzp;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Stream API запити для колекції позицій меню.
 */
public final class MenuItemQueries {

    private MenuItemQueries() {
    }

    /**
     * Повертає позиції меню з часом приготування до 20 хвилин включно.
     *
     * @param items список позицій меню
     * @return відфільтрований список
     */
    public static List<MenuItem> filterByPrepTime(List<MenuItem> items) {
        return streamOf(items)
                .filter(item -> item.getPrepMin() <= 20)
                .toList();
    }

    /**
     * Повертає назви всіх позицій меню.
     *
     * @param items список позицій меню
     * @return список назв
     */
    public static List<String> names(List<MenuItem> items) {
        return streamOf(items)
                .map(MenuItem::getName)
                .toList();
    }

    /**
     * Обчислює середню ціну позицій для кожної категорії.
     *
     * @param items список позицій меню
     * @return карта: категорія -> середня ціна
     */
    public static Map<String, Double> averagePriceByCategory(
            List<MenuItem> items) {

        return streamOf(items)
                .collect(Collectors.groupingBy(
                        MenuItem::getCategory,
                        Collectors.averagingDouble(MenuItem::getPrice)));
    }

    /**
     * Перевіряє список і повертає його як Stream.
     *
     * @param items список позицій меню
     * @return потік елементів
     */
    private static Stream<MenuItem> streamOf(List<MenuItem> items) {
        return Objects.requireNonNull(
                items,
                "Список позицій меню не може бути null")
                .stream();
    }
}