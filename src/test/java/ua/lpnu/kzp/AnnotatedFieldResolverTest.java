package ua.lpnu.kzp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.lang.reflect.Field;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * Тести кешування reflection-полів.
 */
class AnnotatedFieldResolverTest {

    @Test
    void resolvesFieldsInDeterministicOrder()
            throws Exception {

        AnnotatedFieldResolver resolver =
                new AnnotatedFieldResolver();

        List<Field> fields =
                resolver.resolve(
                        MenuItemRecord.class);

        assertEquals(
                List.of(
                        "category",
                        "name",
                        "preparationMinutes",
                        "price",
                        "weightGrams"),
                fields.stream()
                        .map(Field::getName)
                        .toList());
    }

    @Test
    void resolveCachesResult()
            throws Exception {

        AnnotatedFieldResolver resolver =
                new AnnotatedFieldResolver();

        List<Field> first =
                resolver.resolve(
                        MenuItemRecord.class);

        List<Field> second =
                resolver.resolve(
                        MenuItemRecord.class);

        assertSame(first, second);

        assertEquals(
                1,
                resolver.cacheSize());
    }

    @Test
    void clearCacheRemovesCachedFields()
            throws Exception {

        AnnotatedFieldResolver resolver =
                new AnnotatedFieldResolver();

        resolver.resolve(
                MenuItemRecord.class);

        assertEquals(
                1,
                resolver.cacheSize());

        resolver.clearCache();

        assertEquals(
                0,
                resolver.cacheSize());
    }

    @Test
    void resolveWithoutCacheReturnsEqualFields()
            throws Exception {

        AnnotatedFieldResolver resolver =
                new AnnotatedFieldResolver();

        List<String> first =
                resolver.resolveWithoutCache(
                                MenuItemRecord.class)
                        .stream()
                        .map(Field::getName)
                        .toList();

        List<String> second =
                resolver.resolveWithoutCache(
                                MenuItemRecord.class)
                        .stream()
                        .map(Field::getName)
                        .toList();

        assertEquals(first, second);
    }
}