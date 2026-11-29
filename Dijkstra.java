
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.PriorityQueue;

public class Dijkstra {

    private static class Node implements Comparable<Node> {
        int area;
        double distance;

        Node(int area, double distance) {
            this.area = area;
            this.distance = distance;
        }

        @Override
        public int compareTo(Node other) {
            return Double.compare(this.distance, other.distance);
        }
    }

    public static class RouteResult {
        private String route;
        private double totalDistance;

        public RouteResult(String route, double totalDistance) {
            this.route = route;
            this.totalDistance = totalDistance;
        }

        public String getRoute() {
            return route;
        }

        public double getTotalDistance() {
            return totalDistance;
        }
    }

    public RouteResult findShortestRoute(DeliveryGraph graph, String destinationArea) {

        int destination = graph.getAreaIndex(destinationArea);
        int source = graph.getAreaIndex("FoodFlow Hub");

        if (destination == -1) {
            return new RouteResult("Area not found", -1);
        }

        int size = graph.getSize();

        double[] distances = new double[size];
        int[] previous = new int[size];

        Arrays.fill(distances, Double.MAX_VALUE);
        Arrays.fill(previous, -1);

        distances[source] = 0;

        PriorityQueue<Node> queue = new PriorityQueue<>();
        queue.add(new Node(source, 0));

        while (!queue.isEmpty()) {

            Node current = queue.poll();

            if (current.distance > distances[current.area]) {
                continue;
            }

            for (DeliveryGraph.Edge edge :
                    graph.getConnections(current.area)) {

                int next = edge.getDestination();

                double newDistance =
                        distances[current.area] + edge.getDistance();

                if (newDistance < distances[next]) {
                    distances[next] = newDistance;
                    previous[next] = current.area;

                    queue.add(new Node(next, newDistance));
                }
            }
        }

        if (distances[destination] == Double.MAX_VALUE) {
            return new RouteResult("No route available", -1);
        }

        ArrayList<String> path = new ArrayList<>();

        int current = destination;

        while (current != -1) {
            path.add(graph.getAreaName(current));
            current = previous[current];
        }

        Collections.reverse(path);

        return new RouteResult(
            String.join(" → ", path),
            distances[destination]
        );
    }
}
