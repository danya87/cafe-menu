package ua.lpnu.kzp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * Тести generic-сховища.
 */
class RepositoryTest {

    @Test
    void addStoresItem() {
        Repository<String> repository = new Repository<>();

        repository.add("Борщ");

        assertEquals(List.of("Борщ"), repository.all());
    }

    @Test
    void allReturnsAllItems() {
        Repository<String> repository = new Repository<>();

        repository.add("Борщ");
        repository.add("Капучино");

        assertEquals(
                List.of("Борщ", "Капучино"),
                repository.all());
    }

    @Test
    void allReturnsImmutableSnapshot() {
        Repository<String> repository = new Repository<>();

        repository.add("Борщ");

        List<String> snapshot = repository.all();

        assertThrows(
                UnsupportedOperationException.class,
                () -> snapshot.add("Капучино"));
    }

    @Test
    void snapshotDoesNotChangeAfterRepositoryModification() {
        Repository<String> repository = new Repository<>();

        repository.add("Борщ");
        List<String> snapshot = repository.all();

        repository.add("Капучино");

        assertEquals(List.of("Борщ"), snapshot);
        assertEquals(
                List.of("Борщ", "Капучино"),
                repository.all());
    }

    @Test
    void findReturnsMatchingItems() {
        Repository<String> repository = new Repository<>();

        repository.add("Борщ");
        repository.add("Капучино");
        repository.add("Сирники");

        List<String> result =
                repository.find(value -> value.length() > 6);

        assertEquals(
                List.of("Капучино", "Сирники"),
                result);
    }

    @Test
    void findReturnsEmptyListWhenNothingMatches() {
        Repository<String> repository = new Repository<>();

        repository.add("Борщ");

        assertEquals(
                List.of(),
                repository.find(value -> value.startsWith("X")));
    }

    @Test
    void addRejectsNull() {
        Repository<String> repository = new Repository<>();

        assertThrows(
                NullPointerException.class,
                () -> repository.add(null));
    }

    @Test
    void findRejectsNullPredicate() {
        Repository<String> repository = new Repository<>();

        assertThrows(
                NullPointerException.class,
                () -> repository.find(null));
    }
}