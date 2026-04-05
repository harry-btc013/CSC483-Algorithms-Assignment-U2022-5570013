package com.csc483.assignment2.sorting;

/**
 * Implementations of Insertion Sort, Merge Sort, Quick Sort, and Heap Sort
 * with built-in comparison and swap counters for empirical analysis.
 *
 * <p>All methods sort int[] arrays in ascending order in-place (except Merge Sort
 * which uses O(n) auxiliary space).</p>
 *
 * @author [Student Name]
 * @version 1.0
 */
public class SortingAlgorithms {

    // ── Counters (public for benchmark access) ────────────────────────────
    public static long comparisons = 0;
    public static long swaps       = 0;

    public static void resetCounters() { comparisons = 0; swaps = 0; }

    // ══════════════════════════════════════════════════════════════════════
    //  1. INSERTION SORT
    //  Best  O(n)       – already sorted
    //  Avg   O(n²)
    //  Worst O(n²)      – reverse sorted
    //  Space O(1)       – in-place
    //  Stable: YES
    // ══════════════════════════════════════════════════════════════════════

    /**
     * Sorts {@code arr} using insertion sort.
     *
     * <p>Adaptive: degrades gracefully on nearly-sorted data, making it the
     * best choice for small arrays (n &lt; 20) or nearly-sorted inputs.</p>
     */
    public static void insertionSort(int[] arr) {
        if (arr == null || arr.length < 2) return;
        for (int i = 1; i < arr.length; i++) {
            int key = arr[i];
            int j = i - 1;
            while (j >= 0) {
                comparisons++;
                if (arr[j] > key) {
                    arr[j + 1] = arr[j];
                    swaps++;
                    j--;
                } else break;
            }
            arr[j + 1] = key;
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    //  2. MERGE SORT
    //  Best  O(n log n)
    //  Avg   O(n log n)
    //  Worst O(n log n)
    //  Space O(n)       – auxiliary array
    //  Stable: YES
    // ══════════════════════════════════════════════════════════════════════

    /**
     * Sorts {@code arr} using merge sort (top-down recursive).
     *
     * <p>Provides guaranteed O(n log n) performance regardless of input order,
     * making it ideal for real-time systems with strict worst-case requirements.</p>
     */
    public static void mergeSort(int[] arr) {
        if (arr == null || arr.length < 2) return;
        int[] temp = new int[arr.length];
        mergeSortHelper(arr, temp, 0, arr.length - 1);
    }

    private static void mergeSortHelper(int[] arr, int[] temp, int lo, int hi) {
        if (lo >= hi) return;
        int mid = lo + (hi - lo) / 2;
        mergeSortHelper(arr, temp, lo, mid);
        mergeSortHelper(arr, temp, mid + 1, hi);
        merge(arr, temp, lo, mid, hi);
    }

    private static void merge(int[] arr, int[] temp, int lo, int mid, int hi) {
        System.arraycopy(arr, lo, temp, lo, hi - lo + 1);
        int i = lo, j = mid + 1, k = lo;
        while (i <= mid && j <= hi) {
            comparisons++;
            if (temp[i] <= temp[j]) arr[k++] = temp[i++];
            else                    arr[k++] = temp[j++];
        }
        while (i <= mid) arr[k++] = temp[i++];
        while (j <= hi)  arr[k++] = temp[j++];
    }

    // ══════════════════════════════════════════════════════════════════════
    //  3. QUICK SORT  (median-of-three pivot)
    //  Best  O(n log n)
    //  Avg   O(n log n)
    //  Worst O(n²)      – already sorted with naive pivot
    //  Space O(log n)   – stack frames
    //  Stable: NO
    // ══════════════════════════════════════════════════════════════════════

    /**
     * Sorts {@code arr} using quick sort with median-of-three pivot selection.
     *
     * <p>Median-of-three significantly reduces worst-case probability and is
     * the standard industrial choice for average-case optimal performance.</p>
     */
    public static void quickSort(int[] arr) {
        if (arr == null || arr.length < 2) return;
        quickSortHelper(arr, 0, arr.length - 1);
    }

    private static void quickSortHelper(int[] arr, int lo, int hi) {
        if (lo >= hi) return;
        // Cutoff to insertion sort for small sub-arrays (standard optimisation)
        if (hi - lo < 10) {
            insertionSortRange(arr, lo, hi);
            return;
        }
        int pivotIdx = medianOfThree(arr, lo, hi);
        int p = partition(arr, lo, hi, pivotIdx);
        quickSortHelper(arr, lo, p - 1);
        quickSortHelper(arr, p + 1, hi);
    }

    /** Returns index of median of arr[lo], arr[mid], arr[hi]. */
    private static int medianOfThree(int[] arr, int lo, int hi) {
        int mid = lo + (hi - lo) / 2;
        comparisons += 3;
        if (arr[lo] > arr[mid]) swap(arr, lo, mid);
        if (arr[lo] > arr[hi])  swap(arr, lo, hi);
        if (arr[mid] > arr[hi]) swap(arr, mid, hi);
        return mid; // median is now at mid
    }

    private static int partition(int[] arr, int lo, int hi, int pivotIdx) {
        int pivot = arr[pivotIdx];
        swap(arr, pivotIdx, hi); // move pivot to end
        int store = lo;
        for (int i = lo; i < hi; i++) {
            comparisons++;
            if (arr[i] <= pivot) { swap(arr, i, store++); }
        }
        swap(arr, store, hi);
        return store;
    }

    private static void insertionSortRange(int[] arr, int lo, int hi) {
        for (int i = lo + 1; i <= hi; i++) {
            int key = arr[i];
            int j = i - 1;
            while (j >= lo) {
                comparisons++;
                if (arr[j] > key) { arr[j + 1] = arr[j]; swaps++; j--; }
                else break;
            }
            arr[j + 1] = key;
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    //  4. HEAP SORT
    //  Best  O(n log n)
    //  Avg   O(n log n)
    //  Worst O(n log n)
    //  Space O(1)       – in-place
    //  Stable: NO
    // ══════════════════════════════════════════════════════════════════════

    /**
     * Sorts {@code arr} using heap sort (max-heap).
     *
     * <p>Guarantees O(n log n) worst case with O(1) extra space, making it
     * the best choice when both time and space guarantees are required.</p>
     */
    public static void heapSort(int[] arr) {
        if (arr == null || arr.length < 2) return;
        int n = arr.length;
        // Build max-heap
        for (int i = n / 2 - 1; i >= 0; i--) heapify(arr, n, i);
        // Extract elements one by one
        for (int i = n - 1; i > 0; i--) {
            swap(arr, 0, i);          // move current root (max) to end
            heapify(arr, i, 0);       // re-heapify reduced heap
        }
    }

    private static void heapify(int[] arr, int n, int i) {
        int largest = i;
        int l = 2 * i + 1;
        int r = 2 * i + 2;
        if (l < n) { comparisons++; if (arr[l] > arr[largest]) largest = l; }
        if (r < n) { comparisons++; if (arr[r] > arr[largest]) largest = r; }
        if (largest != i) { swap(arr, i, largest); heapify(arr, n, largest); }
    }

    // ── Utility ──────────────────────────────────────────────────────────
    private static void swap(int[] arr, int i, int j) {
        if (i == j) return;
        int t = arr[i]; arr[i] = arr[j]; arr[j] = t;
        swaps++;
    }
}
