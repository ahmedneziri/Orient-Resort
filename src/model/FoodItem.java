package model;

/** A concrete food or drink item available on the restaurant menu. */
public class FoodItem extends MenuItem {
    public FoodItem(String name, String category, int price) {
        super(name, category, price);
    }

    @Override
    public String formatDisplay() {
        return getName() + " (" + getCategory() + ") - " + getPrice() + "den";
    }

    @Override
    public String toString() {
        return formatDisplay();
    }
}
