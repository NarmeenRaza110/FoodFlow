package models;

import java.util.ArrayList;

public class Restaurant {
    private int id;
    private String name;
    private String city;
    private String area;
    private double rating;
    private String deliveryTime;
    private String imageUrl;
    private ArrayList<FoodItem> menu;

    public Restaurant(int id, String name, String city, String area, double rating, String deliveryTime, String imageUrl) {
        this.id = id;
        this.name = name;
        this.city = city;
        this.area = area;
        this.rating = rating;
        this.deliveryTime = deliveryTime;
        this.imageUrl = imageUrl;
        this.menu = new ArrayList<>();
    }

    public void addFoodItem(FoodItem item) {
        menu.add(item);
    }

    public boolean removeFoodItem(int foodId) {
        return menu.removeIf(item -> item.getId() == foodId);
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getCity() { return city; }
    public String getArea() { return area; }
    public double getRating() { return rating; }
    public String getDeliveryTime() { return deliveryTime; }
    public String getImageUrl() { return imageUrl; }
    public ArrayList<FoodItem> getMenu() { return menu; }

    public void setName(String name) { this.name = name; }
    public void setArea(String area) { this.area = area; }
    public void setRating(double rating) { this.rating = rating; }
    public void setDeliveryTime(String deliveryTime) { this.deliveryTime = deliveryTime; }
}
