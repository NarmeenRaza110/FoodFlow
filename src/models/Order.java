package models;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Order {
    private String orderId;
    private int numericId;
    private String customerName;
    private String phone;
    private String address;
    private String area;
    private List<FoodItem> items;
    private double total;
    private String status;
    private int riderId;
    private String riderName;
    private String riderPhone;
    private List<String> route;
    private int distance;
    private List<String> statusHistory;

    public Order(String orderId, int numericId, String customerName, String phone,
                 String address, String area, List<FoodItem> items, double total,
                 List<String> route, int distance) {
        this.orderId = orderId;
        this.numericId = numericId;
        this.customerName = customerName;
        this.phone = phone;
        this.address = address;
        this.area = area;
        this.items = new ArrayList<>(items);
        this.total = total;
        this.status = "Placed";
        this.riderId = -1;
        this.riderName = "Unassigned";
        this.riderPhone = "N/A";
        this.route = route != null ? new ArrayList<>(route) : new ArrayList<>();
        this.distance = distance;
        this.statusHistory = new ArrayList<>();
        addHistory("Placed");
    }

    public void addHistory(String statusLabel) {
        String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        statusHistory.add(time + " - " + statusLabel);
    }

    public String getOrderId() { return orderId; }
    public int getNumericId() { return numericId; }
    public String getCustomerName() { return customerName; }
    public String getPhone() { return phone; }
    public String getAddress() { return address; }
    public String getArea() { return area; }
    public List<FoodItem> getItems() { return items; }
    public double getTotal() { return total; }
    public String getStatus() { return status; }
    public int getRiderId() { return riderId; }
    public String getRiderName() { return riderName; }
    public String getRiderPhone() { return riderPhone; }
    public List<String> getRoute() { return route; }
    public int getDistance() { return distance; }
    public List<String> getStatusHistory() { return statusHistory; }

    public void setStatus(String status) {
        this.status = status;
        addHistory(status);
    }

    public void assignRider(Rider rider) {
        if (rider != null) {
            this.riderId = rider.getId();
            this.riderName = rider.getName();
            this.riderPhone = rider.getPhone();
        }
    }
}
