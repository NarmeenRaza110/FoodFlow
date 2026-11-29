
import java.util.ArrayList;
import java.util.Comparator;

public class FoodSorter {

    private MergeSort mergeSort = new MergeSort();

    // Sort food by price using Merge Sort
    public void sortByPrice(ArrayList<Restaurant> restaurants) {

        ArrayList<Food> allFoods = getAllFoods(restaurants);

        mergeSort.sort(allFoods);

        System.out.println("\n===== FOOD SORTED BY PRICE =====");

        for (Food food : allFoods) {
            food.displayFood();
        }
    }

    // Sort food by name (A to Z)
    public void sortByName(ArrayList<Restaurant> restaurants) {

        ArrayList<Food> allFoods = getAllFoods(restaurants);

        allFoods.sort(
            Comparator.comparing(
                Food::getName,
                String.CASE_INSENSITIVE_ORDER
            )
        );

        System.out.println("\n===== FOOD SORTED BY NAME =====");

        for (Food food : allFoods) {
            food.displayFood();
        }
    }

    // Collect food from all restaurants
    private ArrayList<Food> getAllFoods(ArrayList<Restaurant> restaurants) {

        ArrayList<Food> allFoods = new ArrayList<>();

        for (Restaurant restaurant : restaurants) {
            allFoods.addAll(restaurant.getMenu());
        }

        return allFoods;
    }
}
