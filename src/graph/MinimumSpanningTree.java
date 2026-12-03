package graph;

import java.util.*;

/**
 * Minimum Spanning Tree implementations: Kruskal's Algorithm (Union-Find) and Prim's Algorithm (PriorityQueue).
 */
public class MinimumSpanningTree {

    public static class MSTResult {
        public final String algorithm;
        public final List<DeliveryGraph.Edge> edges;
        public final int totalWeight;

        public MSTResult(String algorithm, List<DeliveryGraph.Edge> edges, int totalWeight) {
            this.algorithm = algorithm;
            this.edges = edges;
            this.totalWeight = totalWeight;
        }
    }

    private static class UnionFind {
        private final Map<String, String> parent = new HashMap<>();

        public UnionFind(Set<String> vertices) {
            for (String v : vertices) parent.put(v, v);
        }

        public String find(String x) {
            if (!parent.get(x).equals(x)) {
                parent.put(x, find(parent.get(x)));
            }
            return parent.get(x);
        }

        public boolean union(String a, String b) {
            String ra = find(a);
            String rb = find(b);
            if (ra.equals(rb)) return false;
            parent.put(ra, rb);
            return true;
        }
    }

    public static MSTResult kruskal(DeliveryGraph graph) {
        List<DeliveryGraph.Edge> allEdges = new ArrayList<>(graph.getAllUniqueEdges());
        allEdges.sort(Comparator.comparingInt(e -> e.weight));

        UnionFind uf = new UnionFind(graph.getVertices());
        List<DeliveryGraph.Edge> mst = new ArrayList<>();
        int totalWeight = 0;

        for (DeliveryGraph.Edge edge : allEdges) {
            if (uf.union(edge.from, edge.to)) {
                mst.add(edge);
                totalWeight += edge.weight;
            }
        }
        return new MSTResult("Kruskal's Algorithm", mst, totalWeight);
    }

    public static MSTResult prim(DeliveryGraph graph, String startVertex) {
        Map<String, List<DeliveryGraph.Edge>> adj = graph.getAdjacencyList();
        if (adj.isEmpty()) return new MSTResult("Prim's Algorithm", List.of(), 0);
        String start = adj.containsKey(startVertex) ? startVertex : adj.keySet().iterator().next();

        Set<String> visited = new HashSet<>();
        PriorityQueue<DeliveryGraph.Edge> pq = new PriorityQueue<>(Comparator.comparingInt(e -> e.weight));
        List<DeliveryGraph.Edge> mst = new ArrayList<>();
        int totalWeight = 0;

        visited.add(start);
        pq.addAll(adj.get(start));

        while (!pq.isEmpty() && visited.size() < adj.size()) {
            DeliveryGraph.Edge edge = pq.poll();
            if (visited.contains(edge.to)) continue;
            visited.add(edge.to);
            mst.add(edge);
            totalWeight += edge.weight;
            for (DeliveryGraph.Edge next : adj.get(edge.to)) {
                if (!visited.contains(next.to)) {
                    pq.offer(next);
                }
            }
        }
        return new MSTResult("Prim's Algorithm", mst, totalWeight);
    }
}
