package graph;

import java.util.*;

/**
 * Dijkstra's Shortest Path Algorithm using PriorityQueue.
 */
public class Dijkstra {
    public static class RouteResult {
        public final List<String> path;
        public final int totalDistance;

        public RouteResult(List<String> path, int totalDistance) {
            this.path = path;
            this.totalDistance = totalDistance;
        }
    }

    private static class NodeDist {
        String node;
        int dist;
        NodeDist(String node, int dist) {
            this.node = node;
            this.dist = dist;
        }
    }

    public static RouteResult shortestPath(DeliveryGraph graph, String source, String destination) {
        Map<String, List<DeliveryGraph.Edge>> adj = graph.getAdjacencyList();
        if (!adj.containsKey(source) || !adj.containsKey(destination)) {
            return new RouteResult(List.of(source, destination), -1);
        }

        Map<String, Integer> dist = new HashMap<>();
        Map<String, String> prev = new HashMap<>();
        for (String v : adj.keySet()) {
            dist.put(v, Integer.MAX_VALUE);
        }
        dist.put(source, 0);

        PriorityQueue<NodeDist> pq = new PriorityQueue<>(Comparator.comparingInt(n -> n.dist));
        pq.offer(new NodeDist(source, 0));

        while (!pq.isEmpty()) {
            NodeDist curr = pq.poll();
            if (curr.dist > dist.get(curr.node)) continue;
            if (curr.node.equals(destination)) break;

            for (DeliveryGraph.Edge edge : adj.get(curr.node)) {
                int newDist = curr.dist + edge.weight;
                if (newDist < dist.get(edge.to)) {
                    dist.put(edge.to, newDist);
                    prev.put(edge.to, curr.node);
                    pq.offer(new NodeDist(edge.to, newDist));
                }
            }
        }

        List<String> path = new LinkedList<>();
        String step = destination;
        if (prev.containsKey(step) || step.equals(source)) {
            while (step != null) {
                path.add(0, step);
                step = prev.get(step);
            }
        }
        int total = dist.getOrDefault(destination, -1);
        return new RouteResult(path, total == Integer.MAX_VALUE ? -1 : total);
    }
}
