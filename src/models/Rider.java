package models;

public class Rider {
    private int id;
    private String name;
    private String phone;
    private String vehicle;
    private boolean available;
    private String currentArea;

    public Rider(int id, String name, String phone, String vehicle, boolean available, String currentArea) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.vehicle = vehicle;
        this.available = available;
        this.currentArea = currentArea;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getVehicle() { return vehicle; }
    public boolean isAvailable() { return available; }
    public String getCurrentArea() { return currentArea; }

    public void setAvailable(boolean available) { this.available = available; }
    public void setCurrentArea(String currentArea) { this.currentArea = currentArea; }
}
