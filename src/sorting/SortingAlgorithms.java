package sorting;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Independent implementations of Bubble, Insertion, Merge, Quick, Radix, Shell, and Bucket Sort.
 */
public class SortingAlgorithms {

    public static SortResult bubbleSort(int[] input, boolean ascending) {
        int[] arr = Arrays.copyOf(input, input.length);
        long comp = 0, swaps = 0;
        long start = System.nanoTime();
        for (int i = 0; i < arr.length - 1; i++) {
            boolean swapped = false;
            for (int j = 0; j < arr.length - 1 - i; j++) {
                comp++;
                if (ascending ? arr[j] > arr[j + 1] : arr[j] < arr[j + 1]) {
                    int tmp = arr[j];
                    arr[j] = arr[j + 1];
                    arr[j + 1] = tmp;
                    swaps++;
                    swapped = true;
                }
            }
            if (!swapped) break;
        }
        return new SortResult("Bubble Sort", arr, comp, swaps, System.nanoTime() - start);
    }

    public static SortResult insertionSort(int[] input, boolean ascending) {
        int[] arr = Arrays.copyOf(input, input.length);
        long comp = 0, swaps = 0;
        long start = System.nanoTime();
        for (int i = 1; i < arr.length; i++) {
            int key = arr[i];
            int j = i - 1;
            while (j >= 0) {
                comp++;
                if (ascending ? arr[j] > key : arr[j] < key) {
                    arr[j + 1] = arr[j];
                    swaps++;
                    j--;
                } else {
                    break;
                }
            }
            arr[j + 1] = key;
        }
        return new SortResult("Insertion Sort", arr, comp, swaps, System.nanoTime() - start);
    }

    public static SortResult mergeSort(int[] input, boolean ascending) {
        int[] arr = Arrays.copyOf(input, input.length);
        long[] stats = new long[2]; // [comparisons, swaps/writes]
        long start = System.nanoTime();
        if (arr.length > 1) {
            mergeSortRec(arr, 0, arr.length - 1, ascending, stats);
        }
        return new SortResult("Merge Sort", arr, stats[0], stats[1], System.nanoTime() - start);
    }

    private static void mergeSortRec(int[] arr, int l, int r, boolean asc, long[] stats) {
        if (l >= r) return;
        int m = l + (r - l) / 2;
        mergeSortRec(arr, l, m, asc, stats);
        mergeSortRec(arr, m + 1, r, asc, stats);
        merge(arr, l, m, r, asc, stats);
    }

    private static void merge(int[] arr, int l, int m, int r, boolean asc, long[] stats) {
        int[] left = Arrays.copyOfRange(arr, l, m + 1);
        int[] right = Arrays.copyOfRange(arr, m + 1, r + 1);
        int i = 0, j = 0, k = l;
        while (i < left.length && j < right.length) {
            stats[0]++;
            if (asc ? left[i] <= right[j] : left[i] >= right[j]) {
                arr[k++] = left[i++];
            } else {
                arr[k++] = right[j++];
            }
            stats[1]++;
        }
        while (i < left.length) { arr[k++] = left[i++]; stats[1]++; }
        while (j < right.length) { arr[k++] = right[j++]; stats[1]++; }
    }

    public static SortResult quickSort(int[] input, boolean ascending) {
        int[] arr = Arrays.copyOf(input, input.length);
        long[] stats = new long[2];
        long start = System.nanoTime();
        if (arr.length > 1) {
            quickSortRec(arr, 0, arr.length - 1, ascending, stats);
        }
        return new SortResult("Quick Sort", arr, stats[0], stats[1], System.nanoTime() - start);
    }

    private static void quickSortRec(int[] arr, int low, int high, boolean asc, long[] stats) {
        if (low < high) {
            int pi = partition(arr, low, high, asc, stats);
            quickSortRec(arr, low, pi - 1, asc, stats);
            quickSortRec(arr, pi + 1, high, asc, stats);
        }
    }

    private static int partition(int[] arr, int low, int high, boolean asc, long[] stats) {
        int pivot = arr[high];
        int i = low - 1;
        for (int j = low; j < high; j++) {
            stats[0]++;
            if (asc ? arr[j] <= pivot : arr[j] >= pivot) {
                i++;
                int tmp = arr[i];
                arr[i] = arr[j];
                arr[j] = tmp;
                stats[1]++;
            }
        }
        int tmp = arr[i + 1];
        arr[i + 1] = arr[high];
        arr[high] = tmp;
        stats[1]++;
        return i + 1;
    }

    /**
     * Radix Sort for non-negative integer keys.
     */
    public static SortResult radixSort(int[] input, boolean ascending) {
        int[] arr = Arrays.copyOf(input, input.length);
        long start = System.nanoTime();
        if (arr.length > 0) {
            int max = Arrays.stream(arr).max().orElse(0);
            for (int exp = 1; max / exp > 0; exp *= 10) {
                countingSortByDigit(arr, exp);
            }
            if (!ascending) {
                for (int i = 0; i < arr.length / 2; i++) {
                    int tmp = arr[i];
                    arr[i] = arr[arr.length - 1 - i];
                    arr[arr.length - 1 - i] = tmp;
                }
            }
        }
        return new SortResult("Radix Sort", arr, 0, arr.length, System.nanoTime() - start);
    }

    private static void countingSortByDigit(int[] arr, int exp) {
        int n = arr.length;
        int[] output = new int[n];
        int[] count = new int[10];
        for (int value : arr) {
            int digit = Math.abs(value / exp) % 10;
            count[digit]++;
        }
        for (int i = 1; i < 10; i++) count[i] += count[i - 1];
        for (int i = n - 1; i >= 0; i--) {
            int digit = Math.abs(arr[i] / exp) % 10;
            output[count[digit] - 1] = arr[i];
            count[digit]--;
        }
        System.arraycopy(output, 0, arr, 0, n);
    }

    public static SortResult shellSort(int[] input, boolean ascending) {
        int[] arr = Arrays.copyOf(input, input.length);
        long comp = 0, swaps = 0;
        long start = System.nanoTime();
        for (int gap = arr.length / 2; gap > 0; gap /= 2) {
            for (int i = gap; i < arr.length; i++) {
                int temp = arr[i];
                int j = i;
                while (j >= gap) {
                    comp++;
                    if (ascending ? arr[j - gap] > temp : arr[j - gap] < temp) {
                        arr[j] = arr[j - gap];
                        swaps++;
                        j -= gap;
                    } else {
                        break;
                    }
                }
                arr[j] = temp;
            }
        }
        return new SortResult("Shell Sort", arr, comp, swaps, System.nanoTime() - start);
    }

    public static SortResult bucketSort(int[] input, boolean ascending) {
        int[] arr = Arrays.copyOf(input, input.length);
        long start = System.nanoTime();
        if (arr.length > 0) {
            int min = Arrays.stream(arr).min().orElse(0);
            int max = Arrays.stream(arr).max().orElse(0);
            int bucketCount = Math.max(1, (int) Math.sqrt(arr.length));
            List<List<Integer>> buckets = new ArrayList<>(bucketCount);
            for (int i = 0; i < bucketCount; i++) buckets.add(new ArrayList<>());

            int range = Math.max(1, max - min + 1);
            for (int val : arr) {
                int idx = (int) ((long) (val - min) * bucketCount / range);
                if (idx >= bucketCount) idx = bucketCount - 1;
                buckets.get(idx).add(val);
            }

            int pos = 0;
            if (ascending) {
                for (List<Integer> b : buckets) {
                    Collections.sort(b);
                    for (int v : b) arr[pos++] = v;
                }
            } else {
                for (int i = bucketCount - 1; i >= 0; i--) {
                    List<Integer> b = buckets.get(i);
                    b.sort(Collections.reverseOrder());
                    for (int v : b) arr[pos++] = v;
                }
            }
        }
        return new SortResult("Bucket Sort", arr, 0, arr.length, System.nanoTime() - start);
    }
}
