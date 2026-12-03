package compression;

import java.util.*;

/**
 * Huffman Coding implementation using PriorityQueue for lossless text compression.
 */
public class HuffmanCoding {

    public static class Node implements Comparable<Node> {
        public final char ch;
        public final int freq;
        public final Node left, right;

        public Node(char ch, int freq, Node left, Node right) {
            this.ch = ch;
            this.freq = freq;
            this.left = left;
            this.right = right;
        }

        public boolean isLeaf() {
            return left == null && right == null;
        }

        @Override
        public int compareTo(Node o) {
            return Integer.compare(this.freq, o.freq);
        }
    }

    public static class HuffmanResult {
        public final String originalText;
        public final Map<Character, Integer> frequencies;
        public final Map<Character, String> codes;
        public final String encodedBits;
        public final String decodedText;
        public final int originalBits;
        public final int encodedBitLength;
        public final double compressionRatio;

        public HuffmanResult(String originalText, Map<Character, Integer> frequencies,
                             Map<Character, String> codes, String encodedBits, String decodedText) {
            this.originalText = originalText;
            this.frequencies = frequencies;
            this.codes = codes;
            this.encodedBits = encodedBits;
            this.decodedText = decodedText;
            this.originalBits = originalText.length() * 8;
            this.encodedBitLength = encodedBits.length();
            this.compressionRatio = originalBits == 0 ? 0.0
                : Math.round((1.0 - ((double) encodedBitLength / originalBits)) * 10000.0) / 100.0;
        }
    }

    public static HuffmanResult compressAndDecompress(String text) {
        if (text == null || text.isEmpty()) {
            return new HuffmanResult("", Map.of(), Map.of(), "", "");
        }

        Map<Character, Integer> freq = new LinkedHashMap<>();
        for (char c : text.toCharArray()) {
            freq.put(c, freq.getOrDefault(c, 0) + 1);
        }

        PriorityQueue<Node> pq = new PriorityQueue<>();
        for (Map.Entry<Character, Integer> entry : freq.entrySet()) {
            pq.offer(new Node(entry.getKey(), entry.getValue(), null, null));
        }

        if (pq.size() == 1) {
            Node only = pq.poll();
            Node root = new Node('\0', only.freq, only, null);
            pq.offer(root);
        }

        while (pq.size() > 1) {
            Node left = pq.poll();
            Node right = pq.poll();
            pq.offer(new Node('\0', left.freq + right.freq, left, right));
        }

        Node root = pq.poll();
        Map<Character, String> codes = new LinkedHashMap<>();
        buildCodes(root, "", codes);

        StringBuilder encoded = new StringBuilder();
        for (char c : text.toCharArray()) {
            encoded.append(codes.get(c));
        }

        String decoded = decode(root, encoded.toString());
        return new HuffmanResult(text, freq, codes, encoded.toString(), decoded);
    }

    private static void buildCodes(Node node, String prefix, Map<Character, String> codes) {
        if (node == null) return;
        if (node.isLeaf()) {
            codes.put(node.ch, prefix.isEmpty() ? "0" : prefix);
            return;
        }
        buildCodes(node.left, prefix + "0", codes);
        buildCodes(node.right, prefix + "1", codes);
    }

    private static String decode(Node root, String bits) {
        if (root == null || bits.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        Node curr = root;
        for (int i = 0; i < bits.length(); i++) {
            curr = bits.charAt(i) == '0' ? curr.left : curr.right;
            if (curr != null && curr.isLeaf()) {
                sb.append(curr.ch);
                curr = root;
            }
        }
        return sb.toString();
    }
}
