package service;

import java.util.Random;
import model.FoodItem;

/** Creates repeatable data for the search benchmark without changing the live menu. */
public final class DataGenerator {
    private static final String[] CATEGORIES = {
            "Burgers", "Desserts", "Drinks", "Pizza", "Salads", "Sandwiches"
    };

    private DataGenerator() {
        // This class contains only a static dataset generator.
    }

    public static FoodItem[] generateItems(int count) {
        if (count <= 0) {
            throw new IllegalArgumentException("Item count must be greater than zero.");
        }

        Random random = new Random(42);
        FoodItem[] items = new FoodItem[count];

        for (int i = 1; i <= count; i++) {
            String name = String.format("Item-%05d", i);
            String category = CATEGORIES[(i - 1) % CATEGORIES.length];
            int price = random.nextInt(751) + 50;
            items[i - 1] = new FoodItem(name, category, price);
        }

        // Shuffle the sorted names so the unbalanced BST does not become a straight line.
        for (int i = items.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            FoodItem temporary = items[i];
            items[i] = items[j];
            items[j] = temporary;
        }

        return items;
    }
}
