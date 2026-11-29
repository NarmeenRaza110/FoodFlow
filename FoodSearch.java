
import java.util.ArrayList;

public class FoodSearch {

    // Search food by ID
    public Food searchById(ArrayList<Restaurant> restaurants, int id) {

        for (Restaurant restaurant : restaurants) {

            for (Food food : restaurant.getMenu()) {

                if (food.getId() == id) {
                    return food;
                }
            }
        }

        return null;
    }

    // Search food by name
    public Food searchByName(ArrayList<Restaurant> restaurants, String name) {

        for (Restaurant restaurant : restaurants) {

            for (Food food : restaurant.getMenu()) {

                if (food.getName().equalsIgnoreCase(name)) {
                    return food;
                }
            }
        }

        return null;
    }
}
