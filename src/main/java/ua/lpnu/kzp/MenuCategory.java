package ua.lpnu.kzp;

/**
 * Категорії позицій меню кафе.
 */
public enum MenuCategory {

    MAIN_DISH("Основні страви"),
    DRINK("Напої"),
    DESSERT("Десерти"),
    APPETIZER("Закуски");

    private final String displayName;

    MenuCategory(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Повертає текстове представлення категорії для CSV.
     *
     * @return назва категорії
     */
    public String displayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}