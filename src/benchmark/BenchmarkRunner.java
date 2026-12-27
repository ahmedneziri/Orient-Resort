package benchmark;

import edu.princeton.cs.algs4.BST;
import edu.princeton.cs.algs4.LinearProbingHashST;
import model.FoodItem;
import service.DataGenerator;

/** Compares ordered BST lookup/range queries with hash-table lookup. */
public final class BenchmarkRunner {
    private static final int[] TEST_SIZES = {100, 1000, 5000, 10000};
    private static final int LOOKUP_COUNT = 2000;

    private BenchmarkRunner() {
        // This class contains only a static benchmark runner.
    }

    public static void runBenchmark() {
        System.out.println("BST vs. LinearProbingHashST Benchmark");
        System.out.println("All tests use separate data structures and do not change the live menu.");
        System.out.println();
        System.out.printf("%7s | %13s | %15s | %13s | %15s | %13s | %15s | %12s | %14s%n",
                "N", "BST insert", "HashST insert", "BST hit 2k", "HashST hit 2k",
                "BST miss 2k", "HashST miss 2k", "BST range", "HashST range");
        System.out.println("--------+---------------+-----------------+---------------+-----------------+---------------+-----------------+--------------+---------------");

        for (int count : TEST_SIZES) {
            runOneSize(count);
        }

        System.out.println();
        System.out.println("LinearProbingHashST normally provides constant-time average exact lookups, while BST supports ordered range queries directly.");
        System.out.println("A BST range query visits the requested key range without scanning every key; these single-run timings are approximate and depend on the machine and data order.");
    }

    private static void runOneSize(int count) {
        FoodItem[] items = DataGenerator.generateItems(count);
        BST<String, FoodItem> bst = new BST<>();
        LinearProbingHashST<String, FoodItem> hashST = new LinearProbingHashST<>();

        long start = System.nanoTime();
        for (FoodItem item : items) {
            bst.put(item.getName(), item);
        }
        double bstInsertTime = elapsedMilliseconds(start);

        start = System.nanoTime();
        for (FoodItem item : items) {
            hashST.put(item.getName(), item);
        }
        double hashInsertTime = elapsedMilliseconds(start);

        start = System.nanoTime();
        for (int i = 0; i < LOOKUP_COUNT; i++) {
            String name = items[i % count].getName();
            bst.get(name);
        }
        double bstExistingTime = elapsedMilliseconds(start);

        start = System.nanoTime();
        for (int i = 0; i < LOOKUP_COUNT; i++) {
            String name = items[i % count].getName();
            hashST.get(name);
        }
        double hashExistingTime = elapsedMilliseconds(start);

        start = System.nanoTime();
        for (int i = 0; i < LOOKUP_COUNT; i++) {
            bst.get("Missing-" + i);
        }
        double bstMissingTime = elapsedMilliseconds(start);

        start = System.nanoTime();
        for (int i = 0; i < LOOKUP_COUNT; i++) {
            hashST.get("Missing-" + i);
        }
        double hashMissingTime = elapsedMilliseconds(start);

        String lowName = String.format("Item-%05d", Math.max(1, count / 10));
        String highName = String.format("Item-%05d", Math.max(1, (count * 3) / 10));

        start = System.nanoTime();
        int bstRangeCount = 0;
        for (String name : bst.keys(lowName, highName)) {
            bstRangeCount++;
        }
        double bstRangeTime = elapsedMilliseconds(start);

        start = System.nanoTime();
        int hashRangeCount = 0;
        for (String name : hashST.keys()) {
            if (name.compareTo(lowName) >= 0 && name.compareTo(highName) <= 0) {
                hashRangeCount++;
            }
        }
        double hashRangeTime = elapsedMilliseconds(start);

        if (bstRangeCount != hashRangeCount) {
            throw new IllegalStateException("BST and HashST returned different range-query counts.");
        }

        System.out.printf("%7d | %13.3f | %15.3f | %13.3f | %15.3f | %13.3f | %15.3f | %12.3f | %14.3f%n",
                count, bstInsertTime, hashInsertTime, bstExistingTime, hashExistingTime,
                bstMissingTime, hashMissingTime, bstRangeTime, hashRangeTime);
        System.out.println("        Range result count: " + bstRangeCount + " items in both structures.");
    }

    private static double elapsedMilliseconds(long startTime) {
        return (System.nanoTime() - startTime) / 1_000_000.0;
    }

    public static void main(String[] args) {
        runBenchmark();
    }
}
