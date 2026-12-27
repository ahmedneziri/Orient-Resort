package model;

import java.util.ArrayList;

/** Represents a physical restaurant table and its currently active order. */
public class RestaurantTable {
    private final int tableNumber;
    private boolean occupied;
    private int guestCount;
    private Order activeOrder;

    public RestaurantTable(int tableNumber) {
        if (tableNumber <= 0) {
            throw new IllegalArgumentException("Table number must be greater than zero.");
        }

        this.tableNumber = tableNumber;
        this.occupied = false;
        this.guestCount = 0;
        this.activeOrder = null;
    }

    public int getTableNumber() {
        return tableNumber;
    }

    public boolean isOccupied() {
        return occupied;
    }

    public int getGuestCount() {
        return guestCount;
    }

    public Order getActiveOrder() {
        return activeOrder;
    }

    public void occupy(int guestCount) {
        if (guestCount <= 0) {
            throw new IllegalArgumentException("Guest count must be greater than zero.");
        }
        this.occupied = true;
        this.guestCount = guestCount;
    }

    public Order getOrCreateOrder() {
        if (this.activeOrder == null || !this.activeOrder.isOpen()) {
            this.activeOrder = new Order(this.tableNumber);
        }
        return this.activeOrder;
    }

    public void addItemToOrder(FoodItem item, int quantity) {
        Order order = getOrCreateOrder();
        order.addOrMergeItem(item, quantity);
    }

    public boolean hasOrderedItems() {
        return occupied && activeOrder != null && !activeOrder.isEmpty();
    }

    public String getStatusLine() {
        if (!occupied) {
            return "Table " + tableNumber + " | Empty";
        }

        String guestLabel = (guestCount == 1) ? "1 guest" : guestCount + " guests";
        if (activeOrder == null || activeOrder.isEmpty()) {
            return "Table " + tableNumber + " | Occupied (" + guestLabel + ")";
        }

        StringBuilder itemsSummary = new StringBuilder();
        ArrayList<OrderItem> orderItems = activeOrder.getItems();
        for (int i = 0; i < orderItems.size(); i++) {
            OrderItem orderItem = orderItems.get(i);
            if (i > 0) {
                itemsSummary.append(", ");
            }
            itemsSummary.append(orderItem.getQuantity())
                    .append(" ")
                    .append(orderItem.getItem().getName());
        }

        return "Table " + tableNumber + " | Occupied (" + guestLabel + " - " + itemsSummary + ")";
    }

    public void resetToEmpty() {
        if (this.activeOrder != null && this.activeOrder.isOpen()) {
            this.activeOrder.close();
        }
        this.activeOrder = null;
        this.guestCount = 0;
        this.occupied = false;
    }
}
