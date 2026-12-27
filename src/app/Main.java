package app;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Scanner;

import benchmark.BenchmarkRunner;
import ds.CustomMergeSort;
import model.FoodItem;
import model.MenuItem;
import model.Order;
import model.OrderItem;
import model.RestaurantTable;
import service.RestaurantService;

/** Console entry point for ORIENT - RESORT. */
public class Main {
    private static final Scanner SCANNER = new Scanner(System.in);
    private static final RestaurantService SERVICE = new RestaurantService();

    public static void main(String[] args) {
        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = readIntInRange("Select option: ", 0, 8);
            System.out.println();

            switch (choice) {
                case 1:
                    handleViewTables();
                    break;
                case 2:
                    handleManageTableAvailability();
                    break;
                case 3:
                    handleViewMenu();
                    break;
                case 4:
                    handleTableOrder();
                    break;
                case 5:
                    handleViewOrderAndReceipt();
                    break;
                case 6:
                    handleSearchAndSortMenu();
                    break;
                case 7:
                    handleKitchenQueueAndPriceHighlights();
                    break;
                case 8:
                    BenchmarkRunner.runBenchmark();
                    break;
                case 0:
                    running = false;
                    System.out.println("Exiting ORIENT - RESORT Console. Goodbye!");
                    break;
                default:
                    break;
            }

            if (running) {
                System.out.println();
            }
        }
        SCANNER.close();
    }

    private static void printMainMenu() {
        System.out.println("==================================");
        System.out.println("    ORIENT - RESORT | CONSOLE");
        System.out.println("==================================");
        System.out.println("1. View Tables");
        System.out.println("2. Manage Table Availability / Add Table");
        System.out.println("3. View Menu");
        System.out.println("4. Table Order (Open / Add Items)");
        System.out.println("5. View Order & Print Receipt");
        System.out.println("6. Search & Sort Menu");
        System.out.println("7. Kitchen Queue & Price Highlights");
        System.out.println("8. Run BST vs. HashST Benchmark");
        System.out.println("0. Exit");
    }

    private static void handleViewTables() {
        for (RestaurantTable table : SERVICE.getTables()) {
            System.out.println(table.getStatusLine());
        }
    }

    private static void handleManageTableAvailability() {
        System.out.println("1. Update Table Status (Free / Busy)");
        System.out.println("2. Add New Table");
        int subOption = readIntInRange("Select option: ", 1, 2);

        if (subOption == 1) {
            RestaurantTable table = promptForExistingTable();
            System.out.println("1. Busy (Occupied)");
            System.out.println("2. Free (Empty)");
            int statusChoice = readIntInRange("Select status: ", 1, 2);

            if (statusChoice == 1) {
                int guests = readPositiveInt("Enter number of guests: ");
                SERVICE.setTableBusy(table.getTableNumber(), guests);
                System.out.println("Updated: " + table.getStatusLine());
            } else {
                SERVICE.setTableFree(table.getTableNumber());
                System.out.println("Updated: " + table.getStatusLine());
            }
        } else {
            RestaurantTable added = SERVICE.addNewTable();
            System.out.println("Table " + added.getTableNumber() + " created. Status: " + added.getStatusLine());
        }
    }

    private static void handleViewMenu() {
        String categoryName = promptForCategory();
        displayCategoryItems(categoryName);
    }

    private static void handleTableOrder() {
        RestaurantTable table = promptForExistingTable();

        if (!table.isOccupied()) {
            int guests = readPositiveInt("Enter number of guests: ");
            SERVICE.setTableBusy(table.getTableNumber(), guests);
            table.getOrCreateOrder();
            System.out.println("Opened order for " + table.getStatusLine());
        } else {
            System.out.println("Current status: " + table.getStatusLine());
            table.getOrCreateOrder();
        }

        boolean addingMore = true;
        while (addingMore) {
            System.out.println();
            String categoryName = promptForCategory();
            ArrayList<MenuItem> items = displayCategoryItems(categoryName);

            int itemIndex = readIntInRange("Select item number (1-" + items.size() + "): ", 1, items.size());
            int quantity = readPositiveInt("Enter quantity: ");

            FoodItem selectedFood = (FoodItem) items.get(itemIndex - 1);
            SERVICE.addItemToTableOrder(table.getTableNumber(), selectedFood, quantity);

            int subtotal = selectedFood.getPrice() * quantity;
            System.out.println("Added: " + quantity + " x " + selectedFood.getName() + " (" + subtotal + "den)");

            addingMore = readYesNo("Add another item? (y/n): ");
        }
    }

    private static void handleViewOrderAndReceipt() {
        RestaurantTable table = promptForExistingTable();

        if (!table.hasOrderedItems()) {
            System.out.println("Table " + table.getTableNumber() + " is Empty or has no ordered items.");
            return;
        }

        System.out.println();
        System.out.println(SERVICE.generateReceipt(table));
        System.out.println();

        boolean freeNow = readYesNo("Will the table be free now? (y/n): ");
        if (freeNow) {
            SERVICE.setTableFree(table.getTableNumber());
            System.out.println("Table " + table.getTableNumber() + " data reset. Status: " + table.getStatusLine());
        } else {
            System.out.println("Table " + table.getTableNumber() + " remains Occupied.");
        }
    }

    private static void handleSearchAndSortMenu() {
        System.out.println("--- SEARCH & SORT MENU ---");
        System.out.println("1. Find Item by Name");
        System.out.println("2. Filter by Price Range");
        System.out.println("3. Sort Menu by Price / Name");
        int choice = readIntInRange("Select option: ", 1, 3);

        if (choice == 1) {
            String name = readNonBlankString("Enter item name: ");
            FoodItem item = SERVICE.findItemByName(name);
            if (item == null) {
                System.out.println("Item not found.");
            } else {
                System.out.println(item.formatDisplay());
            }
        } else if (choice == 2) {
            int minPrice = readNonNegativeInt("Enter minimum price: ");
            int maxPrice = readNonNegativeInt("Enter maximum price: ");
            if (minPrice > maxPrice) {
                System.out.println("Minimum price cannot be greater than maximum price.");
                return;
            }

            ArrayList<FoodItem> matches = SERVICE.findItemsInPriceRange(minPrice, maxPrice);
            if (matches.isEmpty()) {
                System.out.println("No menu items found in this price range.");
            } else {
                for (FoodItem item : matches) {
                    System.out.println(item.formatDisplay());
                }
            }
        } else {
            handleSortedMenu();
        }
    }

    private static void handleSortedMenu() {
        System.out.println("1. Price: Low to High");
        System.out.println("2. Price: High to Low");
        System.out.println("3. Name: A to Z");
        int choice = readIntInRange("Select sorting order: ", 1, 3);

        Comparator<MenuItem> comparator;
        if (choice == 1) {
            comparator = CustomMergeSort.BY_PRICE_ASC;
        } else if (choice == 2) {
            comparator = CustomMergeSort.BY_PRICE_DESC;
        } else {
            comparator = CustomMergeSort.BY_NAME_ASC;
        }

        ArrayList<MenuItem> sortedItems = SERVICE.getMenuSorted(comparator);
        for (MenuItem item : sortedItems) {
            System.out.println(item.formatDisplay());
        }
    }

    private static void handleKitchenQueueAndPriceHighlights() {
        System.out.println("--- KITCHEN QUEUE & PRICE HIGHLIGHTS ---");
        System.out.println("1. View Pending Kitchen Orders");
        System.out.println("2. Serve Next Order");
        System.out.println("3. Show Cheapest / Most Expensive Items");
        int choice = readIntInRange("Select option: ", 1, 3);

        if (choice == 1) {
            ArrayList<Order> pendingOrders = SERVICE.getPendingKitchenOrders();
            if (pendingOrders.isEmpty()) {
                System.out.println("There are no pending kitchen orders.");
                return;
            }

            for (Order order : pendingOrders) {
                System.out.println("Order #" + order.getOrderId()
                        + " | Table " + order.getTableNumber()
                        + " | " + order.getItems().size() + " item types"
                        + " | Total: " + order.calculateTotal() + "den");
            }
        } else if (choice == 2) {
            Order order = SERVICE.serveNextKitchenOrder();
            if (order == null) {
                System.out.println("There are no open orders waiting in the kitchen.");
            } else {
                System.out.println("Next order: #" + order.getOrderId()
                        + " | Table " + order.getTableNumber()
                        + " | Total: " + order.calculateTotal() + "den");
                for (OrderItem item : order.getItems()) {
                    System.out.println(item.getQuantity() + " x " + item.getItem().getName());
                }
            }
        } else {
            handlePriceHighlights();
        }
    }

    private static void handlePriceHighlights() {
        System.out.println("1. Cheapest Items");
        System.out.println("2. Most Expensive Items");
        int choice = readIntInRange("Select option: ", 1, 2);
        int count = readPositiveInt("How many items? ");

        if (choice == 1) {
            for (FoodItem item : SERVICE.getCheapestItems(count)) {
                System.out.println(item.formatDisplay());
            }
        } else {
            for (FoodItem item : SERVICE.getMostExpensiveItems(count)) {
                System.out.println(item.formatDisplay());
            }
        }
    }

    private static String promptForCategory() {
        System.out.println("--- MENU CATEGORIES ---");
        ArrayList<String> categories = SERVICE.getCategories();
        for (int i = 0; i < categories.size(); i++) {
            char letter = (char) ('A' + i);
            System.out.println(letter + ". " + categories.get(i));
        }

        char lastCategory = (char) ('A' + categories.size() - 1);
        while (true) {
            String input = readNonBlankString("Select category (A-" + lastCategory + "): ").toUpperCase();
            if (input.length() == 1) {
                String category = SERVICE.getCategoryNameByCode(input.charAt(0));
                if (category != null) {
                    return category;
                }
            }
            System.out.println("Invalid category. Please enter a letter from A to " + lastCategory + ".");
        }
    }

    private static ArrayList<MenuItem> displayCategoryItems(String categoryName) {
        System.out.println();
        System.out.println("--- " + categoryName.toUpperCase() + " ---");
        ArrayList<MenuItem> items = SERVICE.getItemsByCategory(categoryName);
        for (int i = 0; i < items.size(); i++) {
            System.out.println((i + 1) + ". " + items.get(i).formatDisplay());
        }
        return items;
    }

    private static RestaurantTable promptForExistingTable() {
        int maxTable = SERVICE.getTableCount();
        while (true) {
            int tableNumber = readPositiveInt("Enter table number (1-" + maxTable + "): ");
            RestaurantTable table = SERVICE.findTableByNumber(tableNumber);
            if (table != null) {
                return table;
            }
            System.out.println("Table " + tableNumber + " does not exist. Try again.");
        }
    }

    private static int readIntInRange(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String input = SCANNER.nextLine().trim();
            try {
                int value = Integer.parseInt(input);
                if (value >= min && value <= max) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
                // Ask again when the input is not an integer.
            }
            System.out.println("Invalid input. Enter a number between " + min + " and " + max + ".");
        }
    }

    private static int readPositiveInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = SCANNER.nextLine().trim();
            try {
                int value = Integer.parseInt(input);
                if (value > 0) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
                // Ask again when the input is not an integer.
            }
            System.out.println("Invalid input. Please enter a positive number greater than 0.");
        }
    }

    private static int readNonNegativeInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = SCANNER.nextLine().trim();
            try {
                int value = Integer.parseInt(input);
                if (value >= 0) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
                // Ask again when the input is not an integer.
            }
            System.out.println("Invalid input. Please enter a number greater than or equal to 0.");
        }
    }

    private static String readNonBlankString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = SCANNER.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("Input cannot be blank.");
        }
    }

    private static boolean readYesNo(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = SCANNER.nextLine().trim().toLowerCase();
            if ("y".equals(input)) {
                return true;
            }
            if ("n".equals(input)) {
                return false;
            }
            System.out.println("Invalid input. Please enter 'y' or 'n'.");
        }
    }
}
