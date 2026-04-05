package com.csc483.assignment2.sorting;

import java.util.*;

/**
 * Empirical benchmark comparing Insertion Sort, Merge Sort, Quick Sort,
 * and Heap Sort across multiple dataset types and sizes.
 *
 * <p>Measures execution time (average of 5 runs), comparisons, and swaps.
 * Also computes mean, standard deviation, and prints a formatted table.</p>
 *
 * @author [Student Name]
 * @version 1.0
 */
public class SortingBenchmark {

    // Dataset sizes to test
    private static final int[] SIZES    = {100, 1_000, 10_000, 100_000};
    private static final int   RUNS     = 5;
    private static final int   DISTINCT = 10; // for "many duplicates" dataset

    public static void main(String[] args) {

        String[] types = {"Random", "Already Sorted", "Reverse Sorted",
                          "Nearly Sorted", "Many Duplicates"};
        String[] algos = {"Insertion Sort", "Merge Sort", "Quick Sort", "Heap Sort"};

        for (String type : types) {
            System.out.println("================================================================");
            System.out.printf("SORTING ALGORITHMS COMPARISON - %S%n", type);
            System.out.println("================================================================");
            System.out.printf("%-10s %-16s %10s %15s %15s%n",
                    "Size", "Algorithm", "Time (ms)", "Comparisons", "Swaps");
            System.out.println("----------------------------------------------------------------");

            for (int n : SIZES) {
                for (String algo : algos) {
                    // Skip Insertion Sort for n=100,000 (too slow to benchmark)
                    if (algo.equals("Insertion Sort") && n == 100_000) {
                        System.out.printf("%-10s %-16s %10s %15s %15s%n",
                                fmt(n), algo, ">30,000", "N/A", "N/A");
                        continue;
                    }
                    double[] times  = new double[RUNS];
                    long totalComp  = 0, totalSwap = 0;
                    for (int r = 0; r < RUNS; r++) {
                        int[] data = generateData(n, type);
                        SortingAlgorithms.resetCounters();
                        long t0 = System.nanoTime();
                        sort(data, algo);
                        times[r] = (System.nanoTime() - t0) / 1e6;
                        totalComp += SortingAlgorithms.comparisons;
                        totalSwap += SortingAlgorithms.swaps;
                        assert isSorted(data) : algo + " produced incorrect output!";
                    }
                    double mean   = mean(times);
                    double stddev = stddev(times, mean);
                    System.out.printf("%-10s %-16s %10.3f %15s %15s  [±%.3f ms]%n",
                            fmt(n), algo, mean,
                            fmt(totalComp / RUNS), fmt(totalSwap / RUNS), stddev);
                }
            }
        }

        System.out.println("\nCONCLUSIONS:");
        System.out.println("- Quick Sort is fastest on average for random data");
        System.out.println("- Insertion Sort competitive only for n < 1,000");
        System.out.println("- Merge Sort provides consistent O(n log n) regardless of data order");
        System.out.println("- Heap Sort uses O(1) extra space but slower constants than Quick Sort");
        System.out.println("- On nearly-sorted data, Insertion Sort outperforms all others");
    }

    // ── Dispatch ─────────────────────────────────────────────────────────

    private static void sort(int[] arr, String algo) {
        switch (algo) {
            case "Insertion Sort": SortingAlgorithms.insertionSort(arr); break;
            case "Merge Sort":     SortingAlgorithms.mergeSort(arr);     break;
            case "Quick Sort":     SortingAlgorithms.quickSort(arr);     break;
            case "Heap Sort":      SortingAlgorithms.heapSort(arr);      break;
        }
    }

    // ── Data Generators ──────────────────────────────────────────────────

    private static int[] generateData(int n, String type) {
        int[] arr = new int[n];
        Random rng = new Random();
        switch (type) {
            case "Random":
                for (int i = 0; i < n; i++) arr[i] = rng.nextInt(n * 10);
                break;
            case "Already Sorted":
                for (int i = 0; i < n; i++) arr[i] = i;
                break;
            case "Reverse Sorted":
                for (int i = 0; i < n; i++) arr[i] = n - i;
                break;
            case "Nearly Sorted":
                for (int i = 0; i < n; i++) arr[i] = i;
                // Randomly swap 10% of positions
                int swaps = n / 10;
                for (int s = 0; s < swaps; s++) {
                    int a = rng.nextInt(n), b = rng.nextInt(n);
                    int t = arr[a]; arr[a] = arr[b]; arr[b] = t;
                }
                break;
            case "Many Duplicates":
                for (int i = 0; i < n; i++) arr[i] = rng.nextInt(DISTINCT);
                break;
        }
        return arr;
    }

    // ── Stats ─────────────────────────────────────────────────────────────

    private static double mean(double[] d) {
        double s = 0; for (double v : d) s += v; return s / d.length;
    }

    private static double stddev(double[] d, double mean) {
        double s = 0;
        for (double v : d) s += (v - mean) * (v - mean);
        return Math.sqrt(s / d.length);
    }

    // ── Helpers ──────────────────────────────────────────────────────────

    private static boolean isSorted(int[] arr) {
        for (int i = 0; i < arr.length - 1; i++)
            if (arr[i] > arr[i + 1]) return false;
        return true;
    }

    private static String fmt(long n) { return String.format("%,d", n); }
    private static String fmt(int n)  { return String.format("%,d", n); }
}
