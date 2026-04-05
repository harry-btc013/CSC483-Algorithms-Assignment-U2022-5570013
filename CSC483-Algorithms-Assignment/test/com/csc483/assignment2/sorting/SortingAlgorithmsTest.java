package com.csc483.assignment2.sorting;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Arrays;
import java.util.Random;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive JUnit 5 tests for all four sorting algorithms.
 *
 * @author [Student Name]
 */
@DisplayName("Sorting Algorithm Tests")
class SortingAlgorithmsTest {

    // Generates test cases: [random, sorted, reverse, single, empty, duplicates, null]
    static Stream<int[]> testArrays() {
        Random rng = new Random(42);
        int[] random  = rng.ints(1000, 0, 10000).toArray();
        int[] sorted  = java.util.stream.IntStream.range(0, 1000).toArray();
        int[] reverse = java.util.stream.IntStream.range(0, 1000).map(i -> 999 - i).toArray();
        int[] dups    = rng.ints(1000, 0, 5).toArray();
        return Stream.of(random, sorted, reverse, new int[]{42}, new int[0], dups);
    }

    // Helper: verify sorted ascending
    private static void assertSorted(int[] arr) {
        for (int i = 0; i < arr.length - 1; i++)
            assertTrue(arr[i] <= arr[i + 1],
                    "Not sorted at index " + i + ": " + arr[i] + " > " + arr[i + 1]);
    }

    // Helper: sorts reference with Arrays.sort and compares
    private static void assertCorrect(int[] original, int[] sorted) {
        int[] expected = original.clone();
        Arrays.sort(expected);
        assertArrayEquals(expected, sorted);
    }

    // ── Insertion Sort ───────────────────────────────────────────────────

    @ParameterizedTest(name = "InsertionSort: {index}")
    @MethodSource("testArrays")
    void insertionSortCorrectness(int[] input) {
        int[] original = input.clone();
        SortingAlgorithms.insertionSort(input);
        assertSorted(input);
        assertCorrect(original, input);
    }

    @Test @DisplayName("InsertionSort: null input does not throw")
    void insertionSortNull() { assertDoesNotThrow(() -> SortingAlgorithms.insertionSort(null)); }

    // ── Merge Sort ───────────────────────────────────────────────────────

    @ParameterizedTest(name = "MergeSort: {index}")
    @MethodSource("testArrays")
    void mergeSortCorrectness(int[] input) {
        int[] original = input.clone();
        SortingAlgorithms.mergeSort(input);
        assertSorted(input);
        assertCorrect(original, input);
    }

    @Test @DisplayName("MergeSort: null input does not throw")
    void mergeSortNull() { assertDoesNotThrow(() -> SortingAlgorithms.mergeSort(null)); }

    // ── Quick Sort ───────────────────────────────────────────────────────

    @ParameterizedTest(name = "QuickSort: {index}")
    @MethodSource("testArrays")
    void quickSortCorrectness(int[] input) {
        int[] original = input.clone();
        SortingAlgorithms.quickSort(input);
        assertSorted(input);
        assertCorrect(original, input);
    }

    @Test @DisplayName("QuickSort: null input does not throw")
    void quickSortNull() { assertDoesNotThrow(() -> SortingAlgorithms.quickSort(null)); }

    // ── Heap Sort ────────────────────────────────────────────────────────

    @ParameterizedTest(name = "HeapSort: {index}")
    @MethodSource("testArrays")
    void heapSortCorrectness(int[] input) {
        int[] original = input.clone();
        SortingAlgorithms.heapSort(input);
        assertSorted(input);
        assertCorrect(original, input);
    }

    @Test @DisplayName("HeapSort: null input does not throw")
    void heapSortNull() { assertDoesNotThrow(() -> SortingAlgorithms.heapSort(null)); }

    // ── Counter accuracy ─────────────────────────────────────────────────

    @Test @DisplayName("Comparisons: insertion sort on sorted n=10 is O(n)")
    void insertionSortBestCaseComparisons() {
        int[] arr = {0,1,2,3,4,5,6,7,8,9};
        SortingAlgorithms.resetCounters();
        SortingAlgorithms.insertionSort(arr);
        assertEquals(9, SortingAlgorithms.comparisons, "Sorted input: n-1 comparisons expected");
    }

    @Test @DisplayName("Comparisons: reset works correctly")
    void resetCounters() {
        SortingAlgorithms.mergeSort(new int[]{3,1,2});
        SortingAlgorithms.resetCounters();
        assertEquals(0, SortingAlgorithms.comparisons);
        assertEquals(0, SortingAlgorithms.swaps);
    }
}
