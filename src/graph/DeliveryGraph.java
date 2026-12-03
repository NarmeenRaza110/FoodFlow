package graph;

import java.util.*;

/**
 * Weighted Undirected Graph using Adjacency List for Karachi delivery network.
 */
public class DeliveryGraph {
    public static class Edge {
        public final String from;
        public final String to;
        public final int weight;

        public Edge(String from, String to, int weight) {
            this.from = from;
            this.to = to;
            this.weight = weight;
        }
    }

    private final Map<String, List<Edge>> adj = new LinkedHashMap<>();

    public void addVertex(String name) {
        adj.putIfAbsent(name, new ArrayList<>());
    }

    public void addEdge(String from, String to, int weight) {
        addVertex(from);
        addVertex(to);
        adj.get(from).add(new Edge(from, to, weight));
        adj.get(to).add(new Edge(to, from, weight));
    }

    public void removeEdge(String from, String to) {
        if (adj.containsKey(from)) {
            adj.get(from).removeIf(e -> e.to.equals(to));
        }
        if (adj.containsKey(to)) {
            adj.get(to).removeIf(e -> e.to.equals(from));
        }
    }

    public Map<String, List<Edge>> getAdjacencyList() {
        return adj;
    }

    public Set<String> getVertices() {
        return adj.keySet();
    }

    public List<Edge> getAllUniqueEdges() {
        List<Edge> edges = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (Map.Entry<String, List<Edge>> entry : adj.entrySet()) {
            for (Edge e : entry.getValue()) {
                String key1 = e.from + "->" + e.to;
                String key2 = e.to + "->" + e.from;
                if (!seen.contains(key1) && !seen.contains(key2)) {
                    seen.add(key1);
                    edges.add(e);
                }
            }
        }
        return edges;
    }

    public List<String> bfs(String start) {
        List<String> order = new ArrayList<>();
        if (!adj.containsKey(start)) return order;
        Set<String> visited = new HashSet<>();
        Queue<String> queue = new LinkedList<>();
        visited.add(start);
        queue.offer(start);
        while (!queue.isEmpty()) {
            String curr = queue.poll();
            order.add(curr);
            for (Edge e : adj.get(curr)) {
                if (!visited.contains(e.to)) {
                    visited.add(e.to);
                    queue.offer(e.to);
                }
            }
        }
        return order;
    }

    public List<String> dfs(String start) {
        List<String> order = new ArrayList<>();
        if (!adj.containsKey(start)) return order;
        Set<String> visited = new HashSet<>();
        dfsRec(start, visited, order);
        return order;
    }

    private void dfsRec(String curr, Set<String> visited, List<String> order) {
        visited.add(curr);
        order.add(curr);
        for (Edge e : adj.get(curr)) {
            if (!visited.contains(e.to)) {
                dfsRec(e.to, visited, order);
            }
        }
    }
}
