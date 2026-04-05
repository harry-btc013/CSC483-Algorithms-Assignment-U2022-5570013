package com.csc483.assignment1.search;

import java.util.Random;

/**
 * Benchmark program that generates 100,000 random products and compares
 * sequential vs binary search performance across best, average, and worst cases.
 *
 * <p>Run: {@code java com.csc483.assignment1.search.TechMartBenchmark}</p>
 *
 * @author [Student Name]
 * @version 1.0
 */
public class TechMartBenchmark {

    private static final int N          = 100_000;
    private static final int ID_RANGE   = 200_000;
    private static final int WARM_RUNS  = 3;
    private static final int BENCH_RUNS = 5;

    public static void main(String[] args) {

        // ── 1. Generate dataset ──────────────────────────────────────────
        Product[] products = generateProducts(N);
        // Sort for binary search
        java.util.Arrays.sort(products);

        System.out.println("================================================================");
        System.out.printf("TECHMART SEARCH PERFORMANCE ANALYSIS (n = %,d products)%n", N);
        System.out.println("================================================================");

        // ── 2. Warm JVM ──────────────────────────────────────────────────
        for (int i = 0; i < WARM_RUNS; i++) {
            ProductSearch.sequentialSearchById(products, products[0].getProductId());
            ProductSearch.binarySearchById(products, products[0].getProductId());
        }

        // ── 3. Sequential Search ─────────────────────────────────────────
        System.out.println("\nSEQUENTIAL SEARCH:");

        // Best case: target is the first element
        int bestId = products[0].getProductId();
        double seqBest = benchmarkSearch(products, bestId, false);

        // Average case: random element from the middle
        int avgId = products[N / 2].getProductId();
        double seqAvg = benchmarkSearch(products, avgId, false);

        // Worst case: ID not present in the array
        int worstId = -1;
        double seqWorst = benchmarkSearch(products, worstId, false);

        System.out.printf("  Best Case  (ID found at position 0):  %.3f ms%n", seqBest);
        System.out.printf("  Average Case (random mid-array ID):   %.3f ms%n", seqAvg);
        System.out.printf("  Worst Case (ID not found):            %.3f ms%n", seqWorst);

        // ── 4. Binary Search ─────────────────────────────────────────────
        System.out.println("\nBINARY SEARCH:");

        double binBest  = benchmarkSearch(products, products[N / 2].getProductId(), true);
        double binAvg   = benchmarkSearch(products, avgId, true);
        double binWorst = benchmarkSearch(products, worstId, true);

        System.out.printf("  Best Case  (ID at middle):            %.3f ms%n", binBest);
        System.out.printf("  Average Case (random ID):             %.3f ms%n", binAvg);
        System.out.printf("  Worst Case (ID not found):            %.3f ms%n", binWorst);

        // ── 5. Speed ratio ───────────────────────────────────────────────
        double ratio = seqAvg / binAvg;
        System.out.printf("%nPERFORMANCE IMPROVEMENT: Binary search is ~%.0fx faster on average%n", ratio);

        // ── 6. Hybrid name index ─────────────────────────────────────────
        System.out.println("\nHYBRID NAME SEARCH:");
        ProductSearch ps = new ProductSearch();
        ps.buildNameIndex(products);

        long start = System.nanoTime();
        for (int i = 0; i < BENCH_RUNS; i++) {
            String name = products[new Random().nextInt(N)].getProductName();
            ps.hybridSearchByName(name);
        }
        double hybridSearch = (System.nanoTime() - start) / 1e6 / BENCH_RUNS;

        // Measure addProduct (insert into oversized copy)
        Product[] larger = java.util.Arrays.copyOf(products, N + 100);
        int size = N;
        Product newProd = new Product(ID_RANGE + 1, "NewGadget", "Electronics", 99.99, 10);
        start = System.nanoTime();
        ps.addProduct(larger, size, newProd);
        double hybridInsert = (System.nanoTime() - start) / 1e6;

        System.out.printf("  Average search time: %.3f ms%n", hybridSearch);
        System.out.printf("  Average insert time: %.3f ms%n", hybridInsert);

        System.out.println("================================================================");

        // ── 7. Comparison counts ─────────────────────────────────────────
        System.out.println("\nCOMPARISON COUNTS (single run, worst case):");
        ProductSearch.resetComparisons();
        ProductSearch.sequentialSearchById(products, -1);
        System.out.printf("  Sequential worst-case comparisons: %,d  (expected ~%,d)%n",
                ProductSearch.getComparisons(), N);
        ProductSearch.resetComparisons();
        ProductSearch.binarySearchById(products, -1);
        System.out.printf("  Binary worst-case comparisons:     %,d  (expected ~%d)%n",
                ProductSearch.getComparisons(), (int)(Math.log(N) / Math.log(2)) + 1);
    }

    // ── Helpers ──────────────────────────────────────────────────────────

    /**
     * Runs BENCH_RUNS timed iterations of the chosen search method and returns
     * the average elapsed time in milliseconds.
     */
    private static double benchmarkSearch(Product[] products, int targetId, boolean binary) {
        long total = 0;
        for (int i = 0; i < BENCH_RUNS; i++) {
            long t = System.nanoTime();
            if (binary) ProductSearch.binarySearchById(products, targetId);
            else        ProductSearch.sequentialSearchById(products, targetId);
            total += System.nanoTime() - t;
        }
        return total / 1e6 / BENCH_RUNS;
    }

    /**
     * Generates n products with random IDs (1–200,000), deduplicated,
     * with synthetic names and categories.
     */
    private static Product[] generateProducts(int n) {
        String[] categories = {"Electronics", "Computers", "Mobile", "Accessories", "Gaming"};
        Random rng = new Random(42);
        java.util.Set<Integer> used = new java.util.HashSet<>();
        Product[] arr = new Product[n];
        int i = 0;
        while (i < n) {
            int id = rng.nextInt(ID_RANGE) + 1;
            if (used.add(id)) {
                String name = "Product_" + id;
                String cat  = categories[rng.nextInt(categories.length)];
                double price = 9.99 + rng.nextDouble() * 990;
                int stock    = rng.nextInt(500);
                arr[i++] = new Product(id, name, cat, price, stock);
            }
        }
        return arr;
    }
}
