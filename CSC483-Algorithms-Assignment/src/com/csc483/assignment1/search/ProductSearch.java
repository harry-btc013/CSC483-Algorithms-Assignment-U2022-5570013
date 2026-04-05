package com.csc483.assignment1.search;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * Provides sequential search, binary search, and hybrid (HashMap-backed) search
 * for TechMart's product catalog.
 *
 * <p>Complexity summary:
 * <ul>
 *   <li>sequentialSearchById  – O(n) worst/average, O(1) best</li>
 *   <li>binarySearchById      – O(log n) worst/average, O(1) best</li>
 *   <li>searchByName          – O(n) (unsorted field)</li>
 *   <li>Hybrid nameIndex get  – O(1) amortized</li>
 *   <li>addProduct insert     – O(n) (shift to maintain sorted order)</li>
 * </ul>
 *
 * @author [Student Name]
 * @version 1.0
 */
public class ProductSearch {

    // ── Comparison counter (package-visible for testing) ──────────────────
    static long comparisons = 0;

    /** Resets the global comparison counter. */
    public static void resetComparisons() { comparisons = 0; }
    public static long getComparisons()   { return comparisons; }

    // ══════════════════════════════════════════════════════════════════════
    //  Part B – Core Search Methods
    // ══════════════════════════════════════════════════════════════════════

    /**
     * Sequential (linear) search by product ID.
     *
     * <p>Time Complexity:
     * <ul>
     *   <li>Best  – O(1) : target is at index 0 → 1 comparison</li>
     *   <li>Avg   – O(n) : target is at middle on average → n/2 comparisons</li>
     *   <li>Worst – O(n) : target absent or at last index → n comparisons</li>
     * </ul>
     *
     * @param products array of Product objects (need not be sorted)
     * @param targetId product ID to locate
     * @return matching Product, or {@code null} if not found
     */
    public static Product sequentialSearchById(Product[] products, int targetId) {
        if (products == null) throw new IllegalArgumentException("products array is null");
        for (Product p : products) {
            comparisons++;
            if (p != null && p.getProductId() == targetId) return p;
        }
        return null;
    }

    /**
     * Binary search by product ID.
     *
     * <p><strong>Precondition:</strong> the array MUST be sorted in ascending order of
     * {@code productId}.  Binary search produces undefined results on unsorted input.</p>
     *
     * <p>Time Complexity:
     * <ul>
     *   <li>Best  – O(1)     : target equals mid on first probe → 1 comparison</li>
     *   <li>Avg   – O(log n) : target found after ~log₂n probes</li>
     *   <li>Worst – O(log n) : target absent → ⌊log₂n⌋+1 comparisons</li>
     * </ul>
     *
     * @param products array sorted ascending by productId
     * @param targetId product ID to locate
     * @return matching Product, or {@code null} if not found
     */
    public static Product binarySearchById(Product[] products, int targetId) {
        if (products == null) throw new IllegalArgumentException("products array is null");
        int lo = 0, hi = products.length - 1;
        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2;   // avoids integer overflow
            comparisons++;
            int cmp = Integer.compare(products[mid].getProductId(), targetId);
            if      (cmp == 0) return products[mid];
            else if (cmp  < 0) lo = mid + 1;
            else               hi = mid - 1;
        }
        return null;
    }

    /**
     * Sequential search by product name (case-insensitive, partial match).
     *
     * <p>Binary search cannot be applied here because the array is sorted by ID,
     * not by name.  Time complexity is O(n) in all cases.</p>
     *
     * @param products  array of Product objects
     * @param targetName name (or substring) to search for
     * @return first matching Product, or {@code null} if not found
     */
    public static Product searchByName(Product[] products, String targetName) {
        if (products == null || targetName == null) return null;
        String query = targetName.toLowerCase();
        for (Product p : products) {
            comparisons++;
            if (p != null && p.getProductName().toLowerCase().contains(query)) return p;
        }
        return null;
    }

    // ══════════════════════════════════════════════════════════════════════
    //  Part C – Hybrid Search Approach
    // ══════════════════════════════════════════════════════════════════════

    /**
     * Hybrid name index: maps lower-cased product names to Product objects.
     * Provides O(1) average-case lookup for name-based searches.
     */
    private final Map<String, Product> nameIndex = new HashMap<>();

    /**
     * Builds the name index from an existing product array.
     * Call once at startup; subsequent additions use {@link #addProduct}.
     *
     * <p>Time Complexity: O(n) — one pass through the array.</p>
     *
     * @param products existing product array
     */
    public void buildNameIndex(Product[] products) {
        nameIndex.clear();
        for (Product p : products) {
            if (p != null) nameIndex.put(p.getProductName().toLowerCase(), p);
        }
    }

    /**
     * Looks up a product by exact name using the HashMap index.
     *
     * <p>Time Complexity: O(1) amortised.</p>
     *
     * @param name exact product name (case-insensitive)
     * @return matching Product, or {@code null}
     */
    public Product hybridSearchByName(String name) {
        if (name == null) return null;
        return nameIndex.get(name.toLowerCase());
    }

    /**
     * Inserts a product into a sorted array while maintaining sorted order
     * (insertion into sorted array by shifting elements right).
     *
     * <p>Time Complexity: O(n) worst case (shift all elements right).
     * This is acceptable because products are <em>frequently added but rarely removed</em>,
     * and the dominant operation (search) remains O(log n).</p>
     *
     * <p>For very high insert rates, a balanced BST or skip list would reduce insert
     * complexity to O(log n); see the hybrid analysis section of the report.</p>
     *
     * @param products   sorted array with exactly one {@code null} slot at the end
     * @param size       current number of valid elements
     * @param newProduct product to insert
     * @return new logical size after insertion
     * @throws IllegalStateException if array has no room
     */
    public int addProduct(Product[] products, int size, Product newProduct) {
        if (products == null || newProduct == null)
            throw new IllegalArgumentException("Null argument");
        if (size >= products.length)
            throw new IllegalStateException("Array is full; resize before inserting");

        // Find insertion position using binary search
        int lo = 0, hi = size - 1, pos = size;
        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2;
            if (products[mid].getProductId() < newProduct.getProductId()) lo = mid + 1;
            else { pos = mid; hi = mid - 1; }
        }
        // Shift elements right
        System.arraycopy(products, pos, products, pos + 1, size - pos);
        products[pos] = newProduct;

        // Maintain name index
        nameIndex.put(newProduct.getProductName().toLowerCase(), newProduct);

        return size + 1;
    }
}
