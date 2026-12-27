package ds;

import java.util.Comparator;
import model.MenuItem;

/**
 * Independent, stable, top-down recursive MergeSort implementation.
 *
 * Time complexity: O(N log N) in the best, average, and worst cases.
 * Extra space: O(N) for the auxiliary array and O(log N) for the call stack.
 */
public final class CustomMergeSort {
    public static final Comparator<MenuItem> BY_PRICE_ASC =
            (first, second) -> Integer.compare(first.getPrice(), second.getPrice());

    public static final Comparator<MenuItem> BY_PRICE_DESC =
            (first, second) -> Integer.compare(second.getPrice(), first.getPrice());

    public static final Comparator<MenuItem> BY_NAME_ASC =
            (first, second) -> first.getName().compareToIgnoreCase(second.getName());

    private CustomMergeSort() {
        // This class contains only static sorting methods.
    }

    public static void sort(MenuItem[] items, Comparator<MenuItem> comparator) {
        if (items == null || items.length <= 1 || comparator == null) {
            return;
        }

        MenuItem[] auxiliary = new MenuItem[items.length];
        sort(items, auxiliary, 0, items.length - 1, comparator);
    }

    private static void sort(MenuItem[] items, MenuItem[] auxiliary,
                             int low, int high, Comparator<MenuItem> comparator) {
        if (low >= high) {
            return;
        }

        int middle = low + (high - low) / 2;
        sort(items, auxiliary, low, middle, comparator);
        sort(items, auxiliary, middle + 1, high, comparator);
        merge(items, auxiliary, low, middle, high, comparator);
    }

    private static void merge(MenuItem[] items, MenuItem[] auxiliary,
                              int low, int middle, int high,
                              Comparator<MenuItem> comparator) {
        for (int index = low; index <= high; index++) {
            auxiliary[index] = items[index];
        }

        int left = low;
        int right = middle + 1;

        for (int index = low; index <= high; index++) {
            if (left > middle) {
                items[index] = auxiliary[right++];
            } else if (right > high) {
                items[index] = auxiliary[left++];
            } else if (comparator.compare(auxiliary[left], auxiliary[right]) <= 0) {
                // Taking the left item on equality preserves the original order.
                items[index] = auxiliary[left++];
            } else {
                items[index] = auxiliary[right++];
            }
        }
    }
}
