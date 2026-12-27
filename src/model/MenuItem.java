package model;

/**
 * Common data and display contract for an item on the restaurant menu.
 */
public abstract class MenuItem {
    private final String name;
    private final String category;
    private final int price;

    protected MenuItem(String name, String category, int price) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Menu item name cannot be blank.");
        }
        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Menu item category cannot be blank.");
        }
        if (price < 0) {
            throw new IllegalArgumentException("Menu item price cannot be negative.");
        }

        this.name = name.trim();
        this.category = category.trim();
        this.price = price;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public int getPrice() {
        return price;
    }

    public abstract String formatDisplay();
}
