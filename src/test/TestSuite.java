package test;

import ds.CustomMergeSort;
import model.FoodItem;
import model.MenuItem;
import model.Order;
import service.RestaurantService;

/** Small standalone test runner; no JUnit or other testing library is required. */
public final class TestSuite {
    private static int passedTests;

    private TestSuite() {
        // This class contains only static test methods.
    }

    public static void main(String[] args) {
        passedTests = 0;
        runTest("HashST table lookup", TestSuite::testTableLookup);
        runTest("HashST case-insensitive menu lookup", TestSuite::testMenuLookup);
        runTest("BST duplicate-price handling", TestSuite::testDuplicatePrices);
        runTest("BST price-range edge cases", TestSuite::testPriceRangeEdges);
        runTest("Order merging and local order IDs", TestSuite::testOrderMerging);
        runTest("Table reset and FIFO kitchen queue", TestSuite::testKitchenQueue);
        runTest("CustomMergeSort cases and stability", TestSuite::testMergeSort);
        System.out.println();
        System.out.println(passedTests + " / 7 PASSED");
    }

    private static void runTest(String name, TestOperation operation) {
        try {
            if (operation.run()) {
                passedTests++;
                System.out.println("[PASS] " + name);
            } else {
                System.out.println("[FAIL] " + name);
            }
        } catch (Exception exception) {
            System.out.println("[FAIL] " + name + " - " + exception.getMessage());
        }
    }

    private static boolean testTableLookup() {
        RestaurantService service = new RestaurantService();
        return service.findTableByNumber(2) != null
                && service.findTableByNumber(999) == null;
    }

    private static boolean testMenuLookup() {
        RestaurantService service = new RestaurantService();
        FoodItem lowerCase = service.findItemByName("coca-cola");
        FoodItem upperCase = service.findItemByName("COCA-COLA");
        return lowerCase != null
                && upperCase != null
                && lowerCase == upperCase
                && service.findItemByName("Unknown Item") == null;
    }

    private static boolean testDuplicatePrices() {
        RestaurantService service = new RestaurantService();
        return service.findItemsInPriceRange(80, 80).size() == 5;
    }

    private static boolean testPriceRangeEdges() {
        RestaurantService service = new RestaurantService();
        return !service.findItemsInPriceRange(150, 200).isEmpty()
                && service.findItemsInPriceRange(900, 1000).isEmpty()
                && service.findItemsInPriceRange(200, 150).isEmpty();
    }

    private static boolean testOrderMerging() {
        Order order = new Order(1);
        FoodItem margherita = new FoodItem("Margherita", "Pizza", 260);
        order.addOrMergeItem(margherita, 2);
        order.addOrMergeItem(margherita, 3);

        Order firstOrder = new Order(2);
        Order secondOrder = new Order(3);

        return order.getItems().size() == 1
                && order.getItems().get(0).getQuantity() == 5
                && order.getItems().get(0).getSubtotal() == 1300
                && firstOrder.getOrderId() != secondOrder.getOrderId();
    }

    private static boolean testKitchenQueue() {
        RestaurantService service = new RestaurantService();
        FoodItem margherita = service.findItemByName("Margherita");
        FoodItem cola = service.findItemByName("Coca-Cola");

        int initialQueueSize = service.getPendingKitchenOrders().size();
        service.addItemToTableOrder(1, margherita, 1);
        service.addItemToTableOrder(1, cola, 2);
        int queueSizeAfterTwoItems = service.getPendingKitchenOrders().size();

        service.setTableFree(2);
        boolean tableWasReset = "Table 2 | Empty".equals(service.findTableByNumber(2).getStatusLine());
        Order nextOrder = service.serveNextKitchenOrder();
        Order orderAfterThat = service.serveNextKitchenOrder();

        return initialQueueSize == 2
                && queueSizeAfterTwoItems == initialQueueSize + 1
                && tableWasReset
                && nextOrder != null
                && nextOrder.getTableNumber() == 5
                && orderAfterThat != null
                && orderAfterThat.getTableNumber() == 1;
    }

    private static boolean testMergeSort() {
        MenuItem[] empty = new MenuItem[0];
        CustomMergeSort.sort(empty, CustomMergeSort.BY_PRICE_ASC);

        MenuItem onlyItem = new FoodItem("Only", "Test", 10);
        MenuItem[] single = {onlyItem};
        CustomMergeSort.sort(single, CustomMergeSort.BY_PRICE_ASC);

        MenuItem[] reverse = {
                new FoodItem("Three", "Test", 30),
                new FoodItem("Two", "Test", 20),
                new FoodItem("One", "Test", 10)
        };
        CustomMergeSort.sort(reverse, CustomMergeSort.BY_PRICE_ASC);

        MenuItem[] alreadySorted = {
                new FoodItem("One", "Test", 10),
                new FoodItem("Two", "Test", 20),
                new FoodItem("Three", "Test", 30)
        };
        CustomMergeSort.sort(alreadySorted, CustomMergeSort.BY_PRICE_ASC);

        MenuItem firstAtSamePrice = new FoodItem("First", "Test", 20);
        MenuItem secondAtSamePrice = new FoodItem("Second", "Test", 20);
        MenuItem[] duplicates = {
                new FoodItem("Later", "Test", 30),
                firstAtSamePrice,
                new FoodItem("Earlier", "Test", 10),
                secondAtSamePrice
        };
        CustomMergeSort.sort(duplicates, CustomMergeSort.BY_PRICE_ASC);

        return empty.length == 0
                && single[0] == onlyItem
                && reverse[0].getPrice() == 10
                && reverse[1].getPrice() == 20
                && reverse[2].getPrice() == 30
                && alreadySorted[0].getPrice() == 10
                && alreadySorted[2].getPrice() == 30
                && duplicates[1] == firstAtSamePrice
                && duplicates[2] == secondAtSamePrice;
    }

    private interface TestOperation {
        boolean run() throws Exception;
    }
}
