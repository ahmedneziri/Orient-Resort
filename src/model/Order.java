package model;

import java.time.LocalDateTime;
import java.util.ArrayList;

/** Represents one order opened for a restaurant table. */
public class Order {
    public static final String STATUS_OPEN = "OPEN";
    public static final String STATUS_CLOSED = "CLOSED";

    private static int nextOrderId = 1;

    private final int orderId = nextOrderId++;
    private final int tableNumber;
    private final ArrayList<OrderItem> items;
    private String status;
    private final LocalDateTime createdAt;
    private boolean inKitchenQueue;

    public Order(int tableNumber) {
        if (tableNumber <= 0) {
            throw new IllegalArgumentException("Table number must be greater than zero.");
        }

        this.tableNumber = tableNumber;
        this.items = new ArrayList<>();
        this.status = STATUS_OPEN;
        this.createdAt = LocalDateTime.now();
        this.inKitchenQueue = false;
    }

    public int getOrderId() {
        return orderId;
    }

    public int getTableNumber() {
        return tableNumber;
    }

    public ArrayList<OrderItem> getItems() {
        return items;
    }

    public String getStatus() {
        return status;
    }

    public boolean isOpen() {
        return STATUS_OPEN.equals(status);
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public boolean isInKitchenQueue() {
        return inKitchenQueue;
    }

    public void setInKitchenQueue(boolean inKitchenQueue) {
        this.inKitchenQueue = inKitchenQueue;
    }

    public void addOrMergeItem(FoodItem foodItem, int quantity) {
        if (foodItem == null) {
            throw new IllegalArgumentException("Food item cannot be null.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }
        if (!isOpen()) {
            throw new IllegalStateException("Cannot add items to a closed order.");
        }

        for (OrderItem existing : items) {
            if (existing.getItem().getName().equalsIgnoreCase(foodItem.getName())) {
                existing.addQuantity(quantity);
                return;
            }
        }

        items.add(new OrderItem(foodItem, quantity));
    }

    public int calculateTotal() {
        int total = 0;
        for (OrderItem orderItem : items) {
            total += orderItem.getSubtotal();
        }
        return total;
    }

    public void close() {
        this.status = STATUS_CLOSED;
    }
}
