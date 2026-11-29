
import java.util.ArrayList;

public class Restaurant {

    private int id;
    private String name;
    private String location;
    private ArrayList<Food> menu;

    public Restaurant(int id, String name, String location) {
        this.id = id;
        this.name = name;
        this.location = location;
        menu = new ArrayList<>();
    }

    public void addFood(Food food) {
        if (food != null) {
            menu.add(food);
        }
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getLocation() {
        return location;
    }

    public ArrayList<Food> getMenu() {
        return new ArrayList<>(menu);
    }

    public void displayRestaurant() {
        System.out.println("Restaurant: " + name);
        System.out.println("Location: " + location);
    }

    public void displayMenu() {
        System.out.println("\nID     Food Name              Category        Price");
        System.out.println("--------------------------------------------------------");

        for (Food food : menu) {
            food.displayFood();
        }
    }
}
