package sorting;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

/**
 * External Sorting: Splits large datasets into chunks, sorts each chunk,
 * writes temporary sorted files to temp/, and merges them with a k-way merge.
 */
public class ExternalSort {

    private static class ChunkEntry {
        int value;
        int readerIndex;
        ChunkEntry(int value, int readerIndex) {
            this.value = value;
            this.readerIndex = readerIndex;
        }
    }

    public static SortResult externalSort(int[] input, int chunkSize, boolean ascending) throws IOException {
        long start = System.nanoTime();
        Path tempDir = Paths.get("temp");
        Files.createDirectories(tempDir);

        List<Path> tempFiles = new ArrayList<>();
        int effectiveChunk = Math.max(2, chunkSize);

        // 1. Split into chunks, sort each chunk, write to temp files
        for (int i = 0; i < input.length; i += effectiveChunk) {
            int end = Math.min(input.length, i + effectiveChunk);
            int[] chunk = new int[end - i];
            System.arraycopy(input, i, chunk, 0, chunk.length);
            SortResult chunkSorted = SortingAlgorithms.mergeSort(chunk, ascending);

            Path tempFile = Files.createTempFile(tempDir, "ext_chunk_", ".txt");
            try (BufferedWriter writer = Files.newBufferedWriter(tempFile)) {
                for (int val : chunkSorted.sorted) {
                    writer.write(String.valueOf(val));
                    writer.newLine();
                }
            }
            tempFiles.add(tempFile);
        }

        // 2. K-way merge from temp files
        List<BufferedReader> readers = new ArrayList<>();
        PriorityQueue<ChunkEntry> pq = new PriorityQueue<>(
            ascending
                ? Comparator.comparingInt(e -> e.value)
                : (a, b) -> Integer.compare(b.value, a.value)
        );

        int[] result = new int[input.length];
        int idx = 0;

        try {
            for (int i = 0; i < tempFiles.size(); i++) {
                BufferedReader reader = Files.newBufferedReader(tempFiles.get(i));
                readers.add(reader);
                String line = reader.readLine();
                if (line != null && !line.isEmpty()) {
                    pq.offer(new ChunkEntry(Integer.parseInt(line.trim()), i));
                }
            }

            while (!pq.isEmpty()) {
                ChunkEntry entry = pq.poll();
                result[idx++] = entry.value;
                String nextLine = readers.get(entry.readerIndex).readLine();
                if (nextLine != null && !nextLine.isEmpty()) {
                    pq.offer(new ChunkEntry(Integer.parseInt(nextLine.trim()), entry.readerIndex));
                }
            }
        } finally {
            for (BufferedReader r : readers) {
                try { r.close(); } catch (IOException ignored) {}
            }
            for (Path p : tempFiles) {
                try { Files.deleteIfExists(p); } catch (IOException ignored) {}
            }
        }

        return new SortResult("External Sort", result, 0, tempFiles.size(), System.nanoTime() - start);
    }
}
