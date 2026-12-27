package service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;

import ds.CustomMergeSort;
import edu.princeton.cs.algs4.BST;
import edu.princeton.cs.algs4.LinearProbingHashST;
import edu.princeton.cs.algs4.MaxPQ;
import edu.princeton.cs.algs4.MinPQ;
import edu.princeton.cs.algs4.Queue;
import model.FoodItem;
import model.MenuItem;
import model.Order;
import model.OrderItem;
import model.RestaurantTable;

/** Coordinates the restaurant menu, tables, orders, and course data structures. */
public final class RestaurantService {
    private static final String RECEIPT_DIVIDER = "----------------------------------";

    /** Princeton algs4 LinearProbingHashST: fast lookup of tables by table number. */
    private final LinearProbingHashST<Integer, RestaurantTable> tablesByNumber;

    /** Princeton algs4 LinearProbingHashST: fast case-insensitive lookup of menu items by name. */
    private final LinearProbingHashST<String, FoodItem> menuByName;

    /** Princeton algs4 LinearProbingHashST: maps category letters to category names. */
    private final LinearProbingHashST<Character, String> categoryByCode;

    /** Princeton algs4 BST: groups menu items by price and supports ordered price ranges. */
    private final BST<Integer, ArrayList<FoodItem>> menuByPrice;

    /** Princeton algs4 Queue: stores open orders in the order they entered the kitchen queue. */
    private final Queue<Order> kitchenQueue;

    private final ArrayList<String> categories;

    // This array preserves the exact order in which the original menu was displayed.
    private final FoodItem[] menuItems;
    private int tableCount;

    public RestaurantService() {
        this.tablesByNumber = new LinearProbingHashST<>();
        this.menuByName = new LinearProbingHashST<>();
        this.categoryByCode = new LinearProbingHashST<>();
        this.menuByPrice = new BST<>();
        this.kitchenQueue = new Queue<>();
        this.categories = new ArrayList<>();
        this.tableCount = 0;

        this.menuItems = createOriginalMenu();

        initializeCategories();
        initializeMenuIndexes();
        initializeTables();
    }

    private FoodItem[] createOriginalMenu() {
        return new FoodItem[] {
                // A. Burgers
                new FoodItem("Classic Burger", "Burgers", 220),
                new FoodItem("Cheese Burger", "Burgers", 250),
                new FoodItem("Chicken Burger", "Burgers", 240),

                // B. Desserts
                new FoodItem("Cake", "Desserts", 140),
                new FoodItem("Cheesecake", "Desserts", 160),
                new FoodItem("Pizza Dessert", "Desserts", 200),

                // C. Drinks
                new FoodItem("Coca-Cola", "Drinks", 80),
                new FoodItem("Fanta", "Drinks", 80),
                new FoodItem("Schweppes", "Drinks", 80),
                new FoodItem("Sprite", "Drinks", 80),
                new FoodItem("Ice Tea", "Drinks", 80),
                new FoodItem("Red Bull", "Drinks", 150),
                new FoodItem("Water", "Drinks", 50),
                new FoodItem("Sparkling Water", "Drinks", 60),
                new FoodItem("Espresso", "Drinks", 60),
                new FoodItem("Macchiato", "Drinks", 70),

                // D. Pizza
                new FoodItem("4 Seasons", "Pizza", 320),
                new FoodItem("Tuna", "Pizza", 300),
                new FoodItem("4 Cheeses", "Pizza", 330),
                new FoodItem("Mexicano", "Pizza", 340),
                new FoodItem("Pizza Lahmacun", "Pizza", 280),
                new FoodItem("Margherita", "Pizza", 260),

                // E. Salads
                new FoodItem("Shopska Salad", "Salads", 150),
                new FoodItem("Mixed Salad", "Salads", 140),
                new FoodItem("Greek Salad", "Salads", 180),

                // F. Sandwiches
                new FoodItem("Club Sandwich", "Sandwiches", 200),
                new FoodItem("Chicken Sandwich", "Sandwiches", 190),
                new FoodItem("Tuna Sandwich", "Sandwiches", 190)
        };
    }

    private void initializeCategories() {
        categories.add("Burgers");
        categories.add("Desserts");
        categories.add("Drinks");
        categories.add("Pizza");
        categories.add("Salads");
        categories.add("Sandwiches");

        for (int i = 0; i < categories.size(); i++) {
            char code = (char) ('A' + i);
            categoryByCode.put(code, categories.get(i));
        }
    }

    private void initializeMenuIndexes() {
        for (FoodItem item : menuItems) {
            String key = normalizeName(item.getName());
            menuByName.put(key, item);

            ArrayList<FoodItem> itemsAtPrice = menuByPrice.get(item.getPrice());
            if (itemsAtPrice == null) {
                itemsAtPrice = new ArrayList<>();
                menuByPrice.put(item.getPrice(), itemsAtPrice);
            }
            itemsAtPrice.add(item);
        }
    }

    private void initializeTables() {
        for (int i = 1; i <= 7; i++) {
            addNewTable();
        }

        // Keep the original starting orders and send them through the same queue logic as live orders.
        RestaurantTable table2 = findTableByNumber(2);
        table2.occupy(3);
        addItemToTableOrder(2, findItemByName("Margherita"), 2);
        addItemToTableOrder(2, findItemByName("Coca-Cola"), 3);

        RestaurantTable table5 = findTableByNumber(5);
        table5.occupy(2);
        addItemToTableOrder(5, findItemByName("Shopska Salad"), 1);
    }

    private static String normalizeName(String name) {
        return name.trim().toLowerCase();
    }

    public ArrayList<RestaurantTable> getTables() {
        ArrayList<RestaurantTable> result = new ArrayList<>();
        for (int number = 1; number <= tableCount; number++) {
            RestaurantTable table = tablesByNumber.get(number);
            if (table != null) {
                result.add(table);
            }
        }
        return result;
    }

    public int getTableCount() {
        return tableCount;
    }

    public RestaurantTable findTableByNumber(int tableNumber) {
        if (tableNumber <= 0) {
            return null;
        }
        return tablesByNumber.get(tableNumber);
    }

    public RestaurantTable addNewTable() {
        tableCount++;
        RestaurantTable newTable = new RestaurantTable(tableCount);
        tablesByNumber.put(tableCount, newTable);
        return newTable;
    }

    public void setTableBusy(int tableNumber, int guestCount) {
        if (guestCount <= 0) {
            throw new IllegalArgumentException("Guest count must be greater than zero.");
        }

        RestaurantTable table = findTableByNumber(tableNumber);
        if (table != null) {
            table.occupy(guestCount);
        }
    }

    public void setTableFree(int tableNumber) {
        RestaurantTable table = findTableByNumber(tableNumber);
        if (table != null) {
            table.resetToEmpty();
        }
    }

    public ArrayList<String> getCategories() {
        return new ArrayList<>(categories);
    }

    public String getCategoryNameByCode(char code) {
        return categoryByCode.get(Character.toUpperCase(code));
    }

    public ArrayList<MenuItem> getItemsByCategory(String categoryName) {
        ArrayList<MenuItem> result = new ArrayList<>();
        if (categoryName == null) {
            return result;
        }

        for (FoodItem item : menuItems) {
            if (item.getCategory().equalsIgnoreCase(categoryName)) {
                result.add(item);
            }
        }
        return result;
    }

    public FoodItem findItemByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return null;
        }
        return menuByName.get(normalizeName(name));
    }

    public ArrayList<FoodItem> findItemsInPriceRange(int minPrice, int maxPrice) {
        ArrayList<FoodItem> result = new ArrayList<>();
        if (minPrice < 0 || maxPrice < 0 || minPrice > maxPrice) {
            return result;
        }

        for (Integer price : menuByPrice.keys(minPrice, maxPrice)) {
            ArrayList<FoodItem> itemsAtPrice = menuByPrice.get(price);
            for (FoodItem item : itemsAtPrice) {
                result.add(item);
            }
        }
        return result;
    }

    public ArrayList<MenuItem> getMenuSorted(Comparator<MenuItem> comparator) {
        if (comparator == null) {
            throw new IllegalArgumentException("A sorting comparator is required.");
        }

        MenuItem[] itemsToSort = new MenuItem[menuItems.length];
        for (int i = 0; i < menuItems.length; i++) {
            itemsToSort[i] = menuItems[i];
        }

        CustomMergeSort.sort(itemsToSort, comparator);

        ArrayList<MenuItem> result = new ArrayList<>();
        for (MenuItem item : itemsToSort) {
            result.add(item);
        }
        return result;
    }

    public void addItemToTableOrder(int tableNumber, FoodItem foodItem, int quantity) {
        if (foodItem == null) {
            throw new IllegalArgumentException("Food item cannot be null.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }

        RestaurantTable table = findTableByNumber(tableNumber);
        if (table != null) {
            table.addItemToOrder(foodItem, quantity);
            addOrderToKitchenQueueOnce(table.getActiveOrder());
        }
    }

    private void addOrderToKitchenQueueOnce(Order order) {
        if (order != null && order.isOpen() && !order.isInKitchenQueue()) {
            kitchenQueue.enqueue(order);
            order.setInKitchenQueue(true);
        }
    }

    public ArrayList<Order> getPendingKitchenOrders() {
        ArrayList<Order> result = new ArrayList<>();
        for (Order order : kitchenQueue) {
            if (order.isOpen()) {
                result.add(order);
            }
        }
        return result;
    }

    public Order serveNextKitchenOrder() {
        while (!kitchenQueue.isEmpty()) {
            Order order = kitchenQueue.dequeue();
            order.setInKitchenQueue(false);
            if (order.isOpen()) {
                return order;
            }
        }
        return null;
    }

    public ArrayList<FoodItem> getCheapestItems(int k) {
        if (k <= 0) {
            throw new IllegalArgumentException("The number of items must be greater than zero.");
        }

        Comparator<FoodItem> byPrice =
                (first, second) -> Integer.compare(first.getPrice(), second.getPrice());
        MinPQ<FoodItem> priorityQueue = new MinPQ<>(byPrice);
        for (FoodItem item : menuItems) {
            priorityQueue.insert(item);
        }

        ArrayList<FoodItem> result = new ArrayList<>();
        while (!priorityQueue.isEmpty() && result.size() < k) {
            result.add(priorityQueue.delMin());
        }
        return result;
    }

    public ArrayList<FoodItem> getMostExpensiveItems(int k) {
        if (k <= 0) {
            throw new IllegalArgumentException("The number of items must be greater than zero.");
        }

        Comparator<FoodItem> byPrice =
                (first, second) -> Integer.compare(first.getPrice(), second.getPrice());
        MaxPQ<FoodItem> priorityQueue = new MaxPQ<>(byPrice);
        for (FoodItem item : menuItems) {
            priorityQueue.insert(item);
        }

        ArrayList<FoodItem> result = new ArrayList<>();
        while (!priorityQueue.isEmpty() && result.size() < k) {
            result.add(priorityQueue.delMax());
        }
        return result;
    }

    public String generateReceipt(RestaurantTable table) {
        if (table == null || !table.hasOrderedItems()) {
            throw new IllegalArgumentException("A table with ordered items is required.");
        }

        Order order = table.getActiveOrder();
        LocalDateTime now = LocalDateTime.now();
        String dateStr = now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        String timeStr = now.format(DateTimeFormatter.ofPattern("HH:mm"));

        StringBuilder sb = new StringBuilder();
        sb.append(RECEIPT_DIVIDER).append("\n");
        sb.append("     === ORIENT - RESORT ===").append("\n");
        sb.append(RECEIPT_DIVIDER).append("\n");
        sb.append("DATE : ").append(dateStr).append("   TIME: ").append(timeStr).append("\n");
        sb.append("TABLE: ").append(table.getTableNumber()).append("\n");
        sb.append(RECEIPT_DIVIDER).append("\n");
        sb.append("           == ORDER ==").append("\n");

        for (OrderItem oi : order.getItems()) {
            FoodItem item = oi.getItem();
            sb.append(String.format("%s (%2d x %dden) %dden",
                    item.getName(),
                    oi.getQuantity(),
                    item.getPrice(),
                    oi.getSubtotal())).append("\n");
        }

        sb.append(RECEIPT_DIVIDER).append("\n");
        sb.append("Total: ").append(order.calculateTotal()).append("den").append("\n");
        sb.append(RECEIPT_DIVIDER).append("\n");
        sb.append("Thank you! We hope to see you again.");

        return sb.toString();
    }
}
