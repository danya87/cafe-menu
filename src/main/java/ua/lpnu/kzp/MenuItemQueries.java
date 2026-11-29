package ua.lpnu.kzp;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.Optional;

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
     * Обчислює зведену статистику за ціною.
     *
     * @param items список позицій меню
     * @return статистика ціни
     */
    public static DoubleSummaryStatistics priceStatistics(
            List<MenuItem> items) {

        return streamOf(items)
                .collect(Collectors.summarizingDouble(
                        MenuItem::getPrice));
    }

    /**
     * Повертає перші N позицій меню:
     * спочатку за ціною за спаданням,
     * а при однаковій ціні — за часом приготування за зростанням.
     *
     * @param items список позицій меню
     * @param limit максимальна кількість результатів
     * @return відсортований список
     */
    public static List<MenuItem> topByPrice(
            List<MenuItem> items,
            int limit) {

        if (limit < 0) {
            throw new IllegalArgumentException(
                    "Кількість елементів не може бути від'ємною");
        }

        Comparator<MenuItem> comparator =
                Comparator.comparingDouble(MenuItem::getPrice)
                        .reversed()
                        .thenComparingInt(MenuItem::getPrepMin);

        return streamOf(items)
                .sorted(comparator)
                .limit(limit)
                .toList();
    }

    /**
     * Шукає першу позицію меню з указаною назвою.
     *
     * @param items список позицій меню
     * @param name назва позиції
     * @return знайдений елемент або Optional.empty()
     */
    public static Optional<MenuItem> findByName(
            List<MenuItem> items,
            String name) {

        Objects.requireNonNull(
                name,
                "Назва не може бути null");

        return streamOf(items)
                .filter(item -> item.getName().equals(name))
                .findFirst();
    }

    /**
     * Групує позиції меню за категорією та типом,
     * обчислюючи середню ціну для кожної групи.
     *
     * @param items список позицій меню
     * @return категорія -> тип -> середня ціна
     */
    public static Map<String, Map<MenuKind, Double>>
            averagePriceByCategoryAndKind(List<MenuItem> items) {

        return streamOf(items)
                .collect(Collectors.groupingBy(
                        MenuItem::getCategory,
                        Collectors.groupingBy(
                                MenuItem::getKind,
                                Collectors.averagingDouble(
                                        MenuItem::getPrice))));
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