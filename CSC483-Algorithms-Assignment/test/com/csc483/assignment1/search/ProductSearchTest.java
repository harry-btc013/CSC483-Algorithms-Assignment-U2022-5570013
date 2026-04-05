package com.csc483.assignment1.search;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit 5 tests for ProductSearch.
 * Covers correctness, edge cases, and precondition enforcement.
 *
 * @author [Student Name]
 */
@DisplayName("ProductSearch Tests")
class ProductSearchTest {

    private Product[] sorted;
    private ProductSearch ps;

    @BeforeEach
    void setUp() {
        // Build a small sorted array: IDs 10,20,30,40,50
        sorted = new Product[]{
            new Product(10, "Alpha",   "Electronics", 9.99,  5),
            new Product(20, "Beta",    "Mobile",      19.99, 2),
            new Product(30, "Gamma",   "Gaming",      29.99, 0),
            new Product(40, "Delta",   "Computers",   39.99, 1),
            new Product(50, "Epsilon", "Accessories", 49.99, 9),
        };
        ps = new ProductSearch();
        ps.buildNameIndex(sorted);
    }

    // ── Sequential Search ────────────────────────────────────────────────

    @Test @DisplayName("Sequential: finds first element (best case)")
    void seqBestCase() {
        Product r = ProductSearch.sequentialSearchById(sorted, 10);
        assertNotNull(r);
        assertEquals(10, r.getProductId());
    }

    @Test @DisplayName("Sequential: finds last element (worst case)")
    void seqWorstCase() {
        Product r = ProductSearch.sequentialSearchById(sorted, 50);
        assertNotNull(r);
        assertEquals(50, r.getProductId());
    }

    @Test @DisplayName("Sequential: returns null for missing ID")
    void seqNotFound() {
        assertNull(ProductSearch.sequentialSearchById(sorted, 999));
    }

    @Test @DisplayName("Sequential: null array throws IllegalArgumentException")
    void seqNullArray() {
        assertThrows(IllegalArgumentException.class,
                () -> ProductSearch.sequentialSearchById(null, 10));
    }

    @Test @DisplayName("Sequential: empty array returns null")
    void seqEmptyArray() {
        assertNull(ProductSearch.sequentialSearchById(new Product[0], 10));
    }

    // ── Binary Search ────────────────────────────────────────────────────

    @ParameterizedTest(name = "Binary: finds ID {0}")
    @ValueSource(ints = {10, 20, 30, 40, 50})
    void binFindsAll(int id) {
        Product r = ProductSearch.binarySearchById(sorted, id);
        assertNotNull(r, "Should find product with ID " + id);
        assertEquals(id, r.getProductId());
    }

    @Test @DisplayName("Binary: returns null for missing ID")
    void binNotFound() {
        assertNull(ProductSearch.binarySearchById(sorted, 25));
    }

    @Test @DisplayName("Binary: finds middle element in one comparison (best case)")
    void binBestCase() {
        ProductSearch.resetComparisons();
        Product r = ProductSearch.binarySearchById(sorted, 30); // mid of 5 elements
        assertNotNull(r);
        assertEquals(1, ProductSearch.getComparisons());
    }

    @Test @DisplayName("Binary: null array throws IllegalArgumentException")
    void binNullArray() {
        assertThrows(IllegalArgumentException.class,
                () -> ProductSearch.binarySearchById(null, 10));
    }

    // ── Name Search ──────────────────────────────────────────────────────

    @Test @DisplayName("searchByName: case-insensitive partial match")
    void namePartialMatch() {
        assertNotNull(ProductSearch.searchByName(sorted, "alpha"));
        assertNotNull(ProductSearch.searchByName(sorted, "BETA"));
        assertNotNull(ProductSearch.searchByName(sorted, "amm")); // Gamma
    }

    @Test @DisplayName("searchByName: not found returns null")
    void nameNotFound() {
        assertNull(ProductSearch.searchByName(sorted, "ZZZZ"));
    }

    // ── Hybrid Index ─────────────────────────────────────────────────────

    @Test @DisplayName("Hybrid: exact name lookup")
    void hybridExactName() {
        Product r = ps.hybridSearchByName("alpha");
        assertNotNull(r);
        assertEquals(10, r.getProductId());
    }

    @Test @DisplayName("Hybrid: null returns null")
    void hybridNull() {
        assertNull(ps.hybridSearchByName(null));
    }

    // ── addProduct ───────────────────────────────────────────────────────

    @Test @DisplayName("addProduct: maintains sorted order after insert")
    void addMaintainsSorted() {
        Product[] arr = Arrays.copyOf(sorted, sorted.length + 1);
        Product newP = new Product(25, "Zeta", "Gaming", 24.99, 3);
        int newSize = ps.addProduct(arr, sorted.length, newP);
        assertEquals(6, newSize);
        for (int i = 0; i < newSize - 1; i++) {
            assertTrue(arr[i].getProductId() < arr[i + 1].getProductId());
        }
    }

    @Test @DisplayName("addProduct: updates hybrid name index")
    void addUpdatesIndex() {
        Product[] arr = Arrays.copyOf(sorted, sorted.length + 1);
        Product newP = new Product(25, "Zeta", "Gaming", 24.99, 3);
        ps.addProduct(arr, sorted.length, newP);
        assertNotNull(ps.hybridSearchByName("zeta"));
    }

    @Test @DisplayName("addProduct: full array throws IllegalStateException")
    void addFullArray() {
        assertThrows(IllegalStateException.class,
                () -> ps.addProduct(sorted, sorted.length, new Product(99, "X", "Y", 1, 1)));
    }

    // ── Product class ────────────────────────────────────────────────────

    @Test @DisplayName("Product: invalid arguments throw exceptions")
    void productValidation() {
        assertThrows(IllegalArgumentException.class, () -> new Product(-1, "A", "B", 1, 1));
        assertThrows(IllegalArgumentException.class, () -> new Product(1, "", "B", 1, 1));
        assertThrows(IllegalArgumentException.class, () -> new Product(1, "A", "B", -1, 1));
    }
}
