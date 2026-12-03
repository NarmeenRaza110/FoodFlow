package sorting;

public class SortResult {
    public final String algorithm;
    public final int[] sorted;
    public final long comparisons;
    public final long swaps;
    public final long executionTimeNs;

    public SortResult(String algorithm, int[] sorted, long comparisons, long swaps, long executionTimeNs) {
        this.algorithm = algorithm;
        this.sorted = sorted;
        this.comparisons = comparisons;
        this.swaps = swaps;
        this.executionTimeNs = executionTimeNs;
    }
}
