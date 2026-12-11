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

    /**
     * Відновлює категорію з CSV-представлення.
     *
     * @param value текстове значення
     * @return категорія
     */
    public static MenuCategory fromDisplayName(String value) {
        for (MenuCategory category : values()) {
            if (category.displayName.equals(value)) {
                return category;
            }
        }

        throw new IllegalArgumentException(
                "Unknown menu category: " + value);
    }

    @Override
    public String toString() {
        return displayName;
    }
}