
import java.util.LinkedList;
import java.util.ArrayList;
import java.util.Queue;

public class OrderManager {

    private Queue<Order> orderQueue;
    private ArrayList<Order> allOrders;
    private ArrayList<Order> completedOrders;
    private ArrayList<Rider> riders;

    private DeliveryGraph deliveryGraph;
    private Dijkstra dijkstra;

    private int nextOrderId;
    private int nextCustomerId;

    public OrderManager() {
        orderQueue = new LinkedList<>();
        allOrders = new ArrayList<>();
        completedOrders = new ArrayList<>();
        riders = new ArrayList<>();

        deliveryGraph = new DeliveryGraph();
        dijkstra = new Dijkstra();

        nextOrderId = 1;
        nextCustomerId = 1;

        riders.add(new Rider(1, "Ali", "03000000001", "Bike"));
        riders.add(new Rider(2, "Ahmed", "03000000002", "Bike"));
        riders.add(new Rider(3, "Usman", "03000000003", "Bike"));
    }

    // Existing console application compatibility
    public synchronized Order placeOrder(String customerName, Cart cart) {
        Customer customer = new Customer(
            nextCustomerId++,
            customerName,
            "Not provided",
            "Not provided",
            "Clifton"
        );

        return placeOrder(customer, cart);
    }

    // Place an order with full customer information
    public synchronized Order placeOrder(Customer customer, Cart cart) {

        if (customer == null || cart == null || cart.getItems().isEmpty()) {
            throw new IllegalArgumentException("Invalid customer or cart.");
        }

        if (deliveryGraph.getAreaIndex(customer.getArea()) == -1) {
            throw new IllegalArgumentException("Delivery area is not supported.");
        }

        Order order = new Order(nextOrderId++, customer, cart);

        // Calculate shortest delivery route
        Dijkstra.RouteResult route =
                dijkstra.findShortestRoute(deliveryGraph, customer.getArea());

        order.setDeliveryRoute(
            route.getRoute(),
            route.getTotalDistance()
        );

        // Assign an available rider
        Rider assignedRider = null;

        for (Rider rider : riders) {
            if (rider.isAvailable()) {
                assignedRider = rider;
                break;
            }
        }

        if (assignedRider != null) {
            assignedRider.assignOrder(order.getOrderId());
            order.assignRider(assignedRider);
        }

        orderQueue.add(order);
        allOrders.add(order);

        System.out.println("\nOrder placed successfully!");
        order.displayOrder();

        return order;
    }

    public synchronized Order findOrderById(int orderId) {
        for (Order order : allOrders) {
            if (order.getOrderId() == orderId) {
                return order;
            }
        }

        return null;
    }

    public synchronized boolean updateOrderStatus(int orderId, String newStatus) {

        Order order = findOrderById(orderId);

        if (order == null || newStatus == null) {
            return false;
        }

        String[] allowedStatuses = {
            "Order Placed",
            "Confirmed",
            "Preparing",
            "Out for Delivery",
            "Delivered"
        };

        boolean valid = false;

        for (String status : allowedStatuses) {
            if (status.equalsIgnoreCase(newStatus.trim())) {
                newStatus = status;
                valid = true;
                break;
            }
        }

        if (!valid) {
            return false;
        }

        order.setStatus(newStatus);

        if (newStatus.equals("Delivered")) {
            Rider rider = order.getRider();

            if (rider != null) {
                rider.completeDelivery();
            }

            if (!completedOrders.contains(order)) {
                completedOrders.add(order);
            }

            orderQueue.remove(order);
        }

        return true;
    }

    // Original console application feature
    public synchronized void processNextOrder() {

        Order order = orderQueue.poll();

        if (order == null) {
            System.out.println("No pending orders.");
            return;
        }

        order.setStatus("Processing");
        System.out.println("Processing order: " + order.getOrderId());

        order.setStatus("Delivered");

        if (order.getRider() != null) {
            order.getRider().completeDelivery();
        }

        completedOrders.add(order);

        System.out.println("Order completed successfully!");
    }

    public synchronized void displayPendingOrders() {

        System.out.println("\n===== PENDING ORDERS =====");

        if (orderQueue.isEmpty()) {
            System.out.println("No pending orders.");
            return;
        }

        for (Order order : orderQueue) {
            order.displayOrder();
        }
    }

    public synchronized ArrayList<Order> getAllOrders() {
        return new ArrayList<>(allOrders);
    }

    public synchronized String getOrders() {

        StringBuilder result = new StringBuilder();

        result.append("\n===== ALL ORDERS =====\n");

        for (Order order : allOrders) {
            result.append("Order ID: ")
                  .append(order.getOrderId())
                  .append(" | Customer: ")
                  .append(order.getCustomerName())
                  .append(" | Status: ")
                  .append(order.getStatus())
                  .append("\n");
        }

        if (allOrders.isEmpty()) {
            result.append("No orders found.\n");
        }

        return result.toString();
    }

    public synchronized ArrayList<Rider> getRiders() {
        return new ArrayList<>(riders);
    }
}
