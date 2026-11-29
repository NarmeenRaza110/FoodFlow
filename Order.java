
import java.util.LinkedList;

public class Order {

    private int orderId;
    private Customer customer;
    private LinkedList<Food> items;
    private double totalAmount;
    private String status;
    private LinkedList<String> statusHistory;
    private Rider rider;
    private String deliveryRoute;
    private double routeDistance;

    // Compatibility constructor for the console application
    public Order(int orderId, String customerName, Cart cart) {
        this(orderId,
             new Customer(0, customerName, "Not provided",
                          "Not provided", "Clifton"),
             cart);
    }

    // Compatibility constructor
    public Order(int orderId, String customerName,
                 String deliveryAddress, Cart cart) {
        this(orderId,
             new Customer(0, customerName, "Not provided",
                          deliveryAddress, "Clifton"),
             cart);
    }

    public Order(int orderId, Customer customer, Cart cart) {
        this.orderId = orderId;
        this.customer = customer;
        this.items = cart.getItems();
        this.totalAmount = calculateTotal();
        this.status = "Order Placed";
        this.statusHistory = new LinkedList<>();
        this.statusHistory.add(status);
        this.deliveryRoute = "Route not calculated";
        this.routeDistance = 0;
    }

    private double calculateTotal() {
        double total = 0;

        for (Food food : items) {
            total += food.getPrice();
        }

        return total;
    }

    public int getOrderId() {
        return orderId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public String getCustomerName() {
        return customer.getName();
    }

    public String getDeliveryAddress() {
        return customer.getDeliveryAddress();
    }

    public String getPhone() {
        return customer.getPhone();
    }

    public String getArea() {
        return customer.getArea();
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public String getStatus() {
        return status;
    }

    public LinkedList<Food> getItems() {
        return new LinkedList<>(items);
    }

    public LinkedList<String> getStatusHistory() {
        return new LinkedList<>(statusHistory);
    }

    public Rider getRider() {
        return rider;
    }

    public String getDeliveryRoute() {
        return deliveryRoute;
    }

    public double getRouteDistance() {
        return routeDistance;
    }

    public void assignRider(Rider rider) {
        this.rider = rider;
    }

    public void setDeliveryRoute(String route, double distance) {
        this.deliveryRoute = route;
        this.routeDistance = distance;
    }

    public void setStatus(String status) {
        if (status != null && !status.trim().isEmpty()
                && !this.status.equals(status)) {
            this.status = status;
            statusHistory.add(status);
        }
    }

    public void displayOrder() {
        System.out.println("\n===== ORDER DETAILS =====");
        System.out.println("Order ID: " + orderId);
        System.out.println("Customer: " + getCustomerName());
        System.out.println("Address: " + getDeliveryAddress());

        for (Food food : items) {
            food.displayFood();
        }

        System.out.println("Total: Rs. " + totalAmount);
        System.out.println("Status: " + status);

        if (rider != null) {
            System.out.println("Rider: " + rider.getName());
        }

        System.out.println("Route: " + deliveryRoute);
        System.out.println("=========================");
    }
}
