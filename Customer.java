
public class Customer {

    private int customerId;
    private String name;
    private String phone;
    private String deliveryAddress;
    private String area;

    public Customer(int customerId, String name, String phone,
                    String deliveryAddress, String area) {
        this.customerId = customerId;
        this.name = name;
        this.phone = phone;
        this.deliveryAddress = deliveryAddress;
        this.area = area;
    }

    public int getCustomerId() {
        return customerId;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public String getArea() {
        return area;
    }
}
