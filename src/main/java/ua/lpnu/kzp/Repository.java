package ua.lpnu.kzp;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

/**
 * Універсальне сховище об'єктів.
 *
 * @param <T> тип елементів сховища
 */
public final class Repository<T> {

    private final List<T> items = new ArrayList<>();

    /**
     * Додає елемент до сховища.
     *
     * @param item елемент
     */
    public void add(T item) {
        items.add(Objects.requireNonNull(item, "item cannot be null"));
    }

    /**
     * Повертає незмінний знімок поточного стану сховища.
     *
     * @return незмінний список елементів
     */
    public List<T> all() {
        return List.copyOf(items);
    }

    /**
     * Знаходить елементи, які відповідають заданій умові.
     *
     * @param predicate умова пошуку
     * @return незмінний список знайдених елементів
     */
    public List<T> find(Predicate<? super T> predicate) {
        Objects.requireNonNull(predicate, "predicate cannot be null");

        return items.stream()
                .filter(predicate)
                .toList();
    }
}