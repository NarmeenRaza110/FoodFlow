package utils;

import java.util.*;

public class JsonUtil {

    public static String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    public static String q(String s) {
        return "\"" + escape(s) + "\"";
    }

    public static String stringList(Collection<String> items) {
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (String item : items) {
            if (!first) sb.append(",");
            first = false;
            sb.append(q(item));
        }
        sb.append("]");
        return sb.toString();
    }

    public static String doubleList(Collection<Double> items) {
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (Double item : items) {
            if (!first) sb.append(",");
            first = false;
            sb.append(item);
        }
        sb.append("]");
        return sb.toString();
    }

    public static String intArray(int[] arr) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < arr.length; i++) {
            if (i > 0) sb.append(",");
            sb.append(arr[i]);
        }
        sb.append("]");
        return sb.toString();
    }
}
