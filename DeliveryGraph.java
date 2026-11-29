
import java.util.ArrayList;

public class DeliveryGraph {

    public static class Edge {
        private int destination;
        private double distance;

        public Edge(int destination, double distance) {
            this.destination = destination;
            this.distance = distance;
        }

        public int getDestination() {
            return destination;
        }

        public double getDistance() {
            return distance;
        }
    }

    private String[] areas = {
        "FoodFlow Hub",
        "Clifton",
        "DHA",
        "Saddar",
        "Gulshan",
        "North Nazimabad"
    };

    private ArrayList<ArrayList<Edge>> adjacencyList;

    public DeliveryGraph() {
        adjacencyList = new ArrayList<>();

        for (int i = 0; i < areas.length; i++) {
            adjacencyList.add(new ArrayList<>());
        }

        addRoad(0, 1, 4);
        addRoad(0, 2, 7);
        addRoad(0, 3, 5);
        addRoad(0, 4, 9);
        addRoad(1, 2, 3);
        addRoad(1, 3, 5);
        addRoad(2, 3, 6);
        addRoad(3, 4, 8);
        addRoad(3, 5, 7);
        addRoad(4, 5, 5);
    }

    private void addRoad(int from, int to, double distance) {
        adjacencyList.get(from).add(new Edge(to, distance));
        adjacencyList.get(to).add(new Edge(from, distance));
    }

    public int getAreaIndex(String area) {
        for (int i = 0; i < areas.length; i++) {
            if (areas[i].equalsIgnoreCase(area.trim())) {
                return i;
            }
        }

        return -1;
    }

    public String getAreaName(int index) {
        if (index < 0 || index >= areas.length) {
            return "Unknown";
        }

        return areas[index];
    }

    public int getSize() {
        return areas.length;
    }

    public ArrayList<Edge> getConnections(int areaIndex) {
        return adjacencyList.get(areaIndex);
    }
}
