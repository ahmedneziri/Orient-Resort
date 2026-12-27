# ORIENT - RESORT

**Restaurant Service and Management Console Application**  
**Course:** Data Structures  
**Academic year:** 2026/2027  
**Language:** Java 11 or newer  
**External library:** Princeton Algorithms, 4th Edition (`algs4`)

## Overview

ORIENT - RESORT is a menu-driven Java console application that models the core service workflow of a small restaurant. It manages menu categories and items, table availability, active customer orders, order-line quantities, receipt generation, and a simple FIFO kitchen queue. Additional functions demonstrate menu searching, price-range filtering, sorting, priority-based price selection, and data-structure benchmarking.

The application preserves the original restaurant data: six menu categories, 28 menu items with their supplied prices in den, and seven initial tables. Two tables begin with sample orders:

- **Table 2:** three guests, two Margherita pizzas, and three Coca-Cola drinks.
- **Table 5:** two guests and one Shopska Salad.

The application operates in memory. It does not provide persistent storage, payment processing, tax calculation, user accounts, networking, or a graphical interface.

## Academic scope

The supplied course catalogue describes **Project 10** as a File System Explorer and Search Tool. That project requires a `TrieST` versus `BST` comparison for filename and prefix searching, together with a minimum dataset of 100 files distributed across 20 directories.

ORIENT - RESORT is a restaurant-management application and does not implement the Project 10 file-system requirements. It is presented as a **proposed own-topic project**. The course brief states that an own topic must be approved by the teaching staff before implementation begins. The project should therefore be submitted under that route only after the required approval has been confirmed.

## Features

1. Display the status of all restaurant tables.
2. Change table availability and add new tables.
3. Browse menu items by category.
4. Open or continue a table order and add items with quantities.
5. Merge repeated order lines for the same menu item.
6. Display an order and generate its receipt.
7. Search for a menu item by name.
8. Filter menu items by an inclusive price range.
9. Sort menu items by ascending price, descending price, or name.
10. View pending kitchen orders and serve the next open order in FIFO order.
11. Display the cheapest or most expensive menu items.
12. Run a separate BST-versus-hash-table benchmark.

## Project structure

```text
ORIENT-RESORT/
├── README.md
├── .gitignore
├── lib/
│   └── Algs4.jar
├── src/
│   ├── app/
│   │   └── Main.java
│   ├── benchmark/
│   │   └── BenchmarkRunner.java
│   ├── ds/
│   │   └── CustomMergeSort.java
│   ├── model/
│   │   ├── FoodItem.java
│   │   ├── MenuItem.java
│   │   ├── Order.java
│   │   ├── OrderItem.java
│   │   └── RestaurantTable.java
│   ├── service/
│   │   ├── DataGenerator.java
│   │   └── RestaurantService.java
│   └── test/
│       └── TestSuite.java
└── docs/
    ├── Technical-Report.docx
    ├── Technical-Report.pdf
    ├── evidence/
    │   ├── benchmark-output-sample.png
    │   └── test-suite-output.png
    └── UML/
        ├── ORIENT-RESORT.drawio
        ├── ORIENT-RESORT-UML.pdf
        └── README.md
```

## Package and class design

| Package | Class | Responsibility |
|---|---|---|
| `model` | `MenuItem` | Abstract base class containing immutable name, category, and price fields and the display contract. |
| `model` | `FoodItem` | Concrete menu item with display formatting. |
| `model` | `RestaurantTable` | Stores table number, occupancy, guest count, and the active order reference. |
| `model` | `Order` | Stores order identity, table number, status, creation time, queue state, and its order lines. |
| `model` | `OrderItem` | Holds a `FoodItem` reference and mutable quantity; calculates the line subtotal. |
| `service` | `RestaurantService` | Coordinates menu data, table and order operations, data-structure indexes, kitchen queue, and receipts. |
| `service` | `DataGenerator` | Generates deterministic synthetic menu records for benchmark runs. |
| `ds` | `CustomMergeSort` | Independent, stable, top-down recursive MergeSort implementation. |
| `benchmark` | `BenchmarkRunner` | Compares BST and hash-table operations using isolated generated data. |
| `test` | `TestSuite` | Runs seven standalone tests without JUnit. |
| `app` | `Main` | Console entry point, menu navigation, and input handling. |

### Object relationships

- `FoodItem` inherits from the abstract `MenuItem` class.
- A `RestaurantTable` owns its current active `Order`.
- An `Order` owns a list of `OrderItem` objects.
- Each `OrderItem` references a `FoodItem` already held in the restaurant menu; it does not create a duplicate menu object.
- `RestaurantService` coordinates the application domain objects and the data structures used for lookup and processing.
- `Main` delegates service operations to `RestaurantService`.

The complete UML class diagram is provided in both editable draw.io format and PDF format under `docs/UML/`.

## Data structures and algorithms

| Structure or algorithm | Source | Role |
|---|---|---|
| `LinearProbingHashST<Integer, RestaurantTable>` | Princeton `algs4` | Maps table numbers to table objects. |
| `LinearProbingHashST<String, FoodItem>` | Princeton `algs4` | Finds menu items using normalized item names. |
| `LinearProbingHashST<Character, String>` | Princeton `algs4` | Maps category letters A-F to category names. |
| `BST<Integer, ArrayList<FoodItem>>` | Princeton `algs4` | Indexes menu items by price and supports ordered price-range queries. A list value preserves multiple items with the same price. |
| `Queue<Order>` | Princeton `algs4` | Maintains pending kitchen orders in first-in, first-out order. |
| `MinPQ<FoodItem>` / `MaxPQ<FoodItem>` | Princeton `algs4` | Selects the cheapest or most expensive items using price comparators. |
| `CustomMergeSort` | Independent implementation | Sorts menu items by price or name using top-down recursive MergeSort. |
| `ArrayList` | Java Collections Framework | Maintains display order and stores order lines, grouped prices, and returned results. |

### Complexity overview

Let `N` be the number of indexed menu items, `K` the number of results returned by a range query, and `Q` the number of orders in the kitchen queue.

| Operation | Average or expected time | Worst-case time | Space |
|---|---:|---:|---:|
| Hash-table lookup or insertion | `O(1)` expected | `O(N)` | `O(N)` |
| BST lookup or insertion | `O(log N)` for logarithmic height | `O(N)` | `O(N)` |
| BST range query | `O(log N + K)` for logarithmic height | `O(N + K)` | `O(K)` for returned results |
| Queue enqueue or dequeue | `O(1)` | `O(1)` | `O(Q)` |
| MinPQ or MaxPQ insert/delete-top | `O(log N)` typical | `O(N)` during a resizing operation | `O(N)` |
| CustomMergeSort | `O(N log N)` | `O(N log N)` | `O(N)` auxiliary array and `O(log N)` call stack |

The Princeton `BST` is not self-balancing. Its logarithmic costs depend on tree height; a chain-shaped tree has linear operations. Hash-table `O(1)` is an expected or average cost, not a worst-case guarantee.

## Benchmark methodology and recorded sample

`BenchmarkRunner` creates fresh `BST<String, FoodItem>` and `LinearProbingHashST<String, FoodItem>` instances for each run. It does not modify the live restaurant menu or table state.

- Dataset sizes configured by the program: `100`, `1,000`, `5,000`, and `10,000` records.
- Lookup workload: `2,000` successful and `2,000` unsuccessful searches per structure and dataset size.
- Operations measured: insertion, successful lookup, unsuccessful lookup, and an ordered range query.
- Timing: `System.nanoTime()`, displayed in milliseconds to three decimal places.
- Range validation: the BST result count is compared with a full key scan in the hash table.

The following values are the recorded single-run sample visible in the development console. They are environment-specific and should not be treated as general performance guarantees.

| N | BST insert (ms) | Hash insert (ms) | BST hit 2k (ms) | Hash hit 2k (ms) | BST miss 2k (ms) | Hash miss 2k (ms) | BST range (ms) | Hash scan (ms) |
|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| 100 | 0.761 | 0.080 | 1.044 | 0.292 | 3.342 | 0.658 | 1.200 | 0.048 |
| 1,000 | 0.467 | 1.214 | 0.443 | 0.875 | 0.388 | 1.281 | 0.110 | 0.288 |

The recorded output includes full timing rows for 100 and 1,000 records. Although the program is configured for 5,000 and 10,000 records, those two timing rows are not included in the current evidence set. Single-run values vary with JVM state, input order, resizing, and machine load; repeated runs are recommended for a more reliable evaluation.

## Automated testing

Run `test.TestSuite` to execute the standalone test runner. The seven test groups cover:

1. Table lookup for an existing and a missing table number.
2. Case-insensitive menu lookup and missing-name behavior.
3. Preservation of all five menu items priced at 80 den.
4. Normal, empty, and reversed price-range cases.
5. Order-item merging and unique local order IDs.
6. Table reset behavior and FIFO kitchen queue processing.
7. MergeSort ordering, edge cases, and stability.

The captured IDE output under `docs/evidence/` shows all seven individual test cases marked PASS. The aggregate summary line is outside the captured viewport.

## Requirements

- Java Development Kit (JDK) 11 or newer.
- No Maven, Gradle, JUnit, or additional third-party libraries are required.


### Windows PowerShell

```powershell
New-Item -ItemType Directory -Force out | Out-Null
$sourceFiles = Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -cp "lib/algs4.jar" -d out $sourceFiles

java -cp "out;lib/algs4.jar" app.Main
java -cp "out;lib/algs4.jar" test.TestSuite
java -cp "out;lib/algs4.jar" benchmark.BenchmarkRunner
```

### macOS or Linux

```bash
mkdir -p out
javac -cp "lib/algs4.jar" -d out $(find src -name '*.java')

java -cp "out:lib/algs4.jar" app.Main
java -cp "out:lib/algs4.jar" test.TestSuite
java -cp "out:lib/algs4.jar" benchmark.BenchmarkRunner
```

### IntelliJ IDEA

1. Open the `ORIENT-RESORT` directory as a project.
2. Set the project SDK to JDK 11 or newer.
3. Mark `src` as the Sources Root if IntelliJ has not done so automatically.
4. Open **File → Project Structure → Modules → Dependencies**.
5. Add `lib/algs4.jar` using **+ → JARs or Directories**, then apply the change.
6. Create run configurations for `app.Main`, `test.TestSuite`, and `benchmark.BenchmarkRunner`.

## Documentation

- `docs/Technical-Report.pdf` is the report for reading and printing.
- `docs/Technical-Report.docx` is the editable report source.
- `docs/UML/ORIENT-RESORT.drawio` is the editable UML class diagram.
- `docs/UML/ORIENT-RESORT-UML.pdf` is the print-ready UML export.
- `docs/evidence/` contains captured test and benchmark console output.

## References

1. Sedgewick, R. and Wayne, K. *Algorithms, 4th Edition*. Princeton University. <https://algs4.cs.princeton.edu/home/>.
2. Princeton University. *Algorithms, 4th Edition - algs4 library and API documentation*. <https://algs4.cs.princeton.edu/code/>.
3. International Balkan University. *Data Structures Individual Term Project: Assignment Brief and Project Catalogue*, Academic Year 2026/2027.
4. Oracle. *Java Platform, Standard Edition 11 API Documentation*. <https://docs.oracle.com/en/java/javase/11/docs/api/>.
