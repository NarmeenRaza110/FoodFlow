
public class Rider {

    private int riderId;
    private String name;
    private String phone;
    private String vehicle;
    private boolean available;
    private int assignedOrderId;

    public Rider(int riderId, String name, String phone, String vehicle) {
        this.riderId = riderId;
        this.name = name;
        this.phone = phone;
        this.vehicle = vehicle;
        this.available = true;
        this.assignedOrderId = -1;
    }

    public int getRiderId() {
        return riderId;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public String getVehicle() {
        return vehicle;
    }

    public boolean isAvailable() {
        return available;
    }

    public int getAssignedOrderId() {
        return assignedOrderId;
    }

    public void assignOrder(int orderId) {
        this.assignedOrderId = orderId;
        this.available = false;
    }

    public void completeDelivery() {
        this.assignedOrderId = -1;
        this.available = true;
    }
}
