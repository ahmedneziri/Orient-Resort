package model;

/** One menu item and its quantity inside a restaurant order. */
public class OrderItem {
    private final FoodItem item;
    private int quantity;

    public OrderItem(FoodItem item, int quantity) {
        if (item == null) {
            throw new IllegalArgumentException("Order item cannot be null.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }

        this.item = item;
        this.quantity = quantity;
    }

    public FoodItem getItem() {
        return item;
    }

    public int getQuantity() {
        return quantity;
    }

    public void addQuantity(int additionalQuantity) {
        if (additionalQuantity <= 0) {
            throw new IllegalArgumentException("Additional quantity must be greater than zero.");
        }
        this.quantity += additionalQuantity;
    }

    public int getSubtotal() {
        return item.getPrice() * quantity;
    }
}
