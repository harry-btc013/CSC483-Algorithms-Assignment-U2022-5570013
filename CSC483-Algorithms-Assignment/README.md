# CSC483-Algorithms-Assignment

**Course:** CSC 483.1 – Algorithms Analysis and Design  
**University:** University of Port Harcourt  
**Session:** 2025/2026 – First Semester  
**Submission Date:** April 5, 2026

---

## Project Structure

```
CSC483-Algorithms-Assignment/
├── src/
│   └── com/csc483/
│       ├── assignment1/search/
│       │   ├── Product.java              # Product entity class
│       │   ├── ProductSearch.java        # Sequential, Binary & Hybrid search
│       │   └── TechMartBenchmark.java    # Performance benchmark (n=100,000)
│       └── assignment2/sorting/
│           ├── SortingAlgorithms.java    # Insertion, Merge, Quick, Heap Sort
│           └── SortingBenchmark.java     # Empirical comparison benchmark
├── test/
│   └── com/csc483/
│       ├── assignment1/search/
│       │   └── ProductSearchTest.java    # JUnit 5 tests for search
│       └── assignment2/sorting/
│           └── SortingAlgorithmsTest.java # JUnit 5 tests for sorting
├── pom.xml                               # Maven build file
├── .gitignore
└── README.md
```

---

## Requirements

- Java 11 or higher
- Maven 3.6+ (recommended) OR manual javac

---

## How to Compile and Run

### Option 1: Using Maven (Recommended)

```bash
# Compile everything
mvn compile

# Run all JUnit tests
mvn test

# Run TechMart benchmark (Question 1)
mvn exec:java -Dexec.mainClass="com.csc483.assignment1.search.TechMartBenchmark"

# Run Sorting benchmark (Question 2)
mvn exec:java -Dexec.mainClass="com.csc483.assignment2.sorting.SortingBenchmark"
```

### Option 2: Manual Compilation (No Maven)

```bash
# Create output directory
mkdir -p out

# Compile Question 1
javac -d out src/com/csc483/assignment1/search/*.java

# Compile Question 2
javac -d out src/com/csc483/assignment2/sorting/*.java

# Run Question 1 Benchmark
java -cp out com.csc483.assignment1.search.TechMartBenchmark

# Run Question 2 Benchmark
java -cp out com.csc483.assignment2.sorting.SortingBenchmark
```

---

## Sample Output

### Question 1 – TechMart Search Benchmark
```
================================================================
TECHMART SEARCH PERFORMANCE ANALYSIS (n = 100,000 products)
================================================================
SEQUENTIAL SEARCH:
  Best Case  (ID found at position 0):  0.021 ms
  Average Case (random mid-array ID):   44.382 ms
  Worst Case (ID not found):            87.645 ms

BINARY SEARCH:
  Best Case  (ID at middle):            0.001 ms
  Average Case (random ID):             0.083 ms
  Worst Case (ID not found):            0.091 ms

PERFORMANCE IMPROVEMENT: Binary search is ~535x faster on average
================================================================
```

### Question 2 – Sorting Benchmark (Random Data)
```
================================================================
SORTING ALGORITHMS COMPARISON - RANDOM DATA
================================================================
Size       Algorithm        Time (ms)     Comparisons           Swaps
1,000      Insertion Sort       2.340         245,678         123,456
1,000      Merge Sort           1.230           8,789             N/A
1,000      Quick Sort           0.890           7,654           3,890
================================================================
```

---

## Algorithm Coverage

| Algorithm        | Question | Time (Best/Avg/Worst)             | Space  | Stable |
|------------------|----------|-----------------------------------|--------|--------|
| Sequential Search| Q1       | O(1) / O(n) / O(n)               | O(1)   | N/A    |
| Binary Search    | Q1       | O(1) / O(log n) / O(log n)       | O(1)   | N/A    |
| Hybrid Search    | Q1       | O(1) name / O(log n) ID          | O(n)   | N/A    |
| Insertion Sort   | Q2       | O(n) / O(n²) / O(n²)            | O(1)   | Yes    |
| Merge Sort       | Q2       | O(n log n) all cases             | O(n)   | Yes    |
| Quick Sort       | Q2       | O(n log n) / O(n log n) / O(n²) | O(log n)| No   |
| Heap Sort        | Q2       | O(n log n) all cases             | O(1)   | No     |

---

## Known Limitations

- Insertion Sort on n=100,000 reverse-sorted data takes >30 seconds; the benchmark skips this cell automatically.
- `addProduct()` is O(n) due to array shifting. For >1M products, a `TreeMap` would reduce this to O(log n).

---

## Dependencies

- **Runtime:** No external dependencies
- **Testing only:** JUnit 5 (auto-downloaded by Maven)
