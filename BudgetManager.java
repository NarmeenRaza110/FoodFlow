
import java.util.ArrayList;

public class BudgetManager {

    private double budget;

    public BudgetManager(double budget) {

        if (budget < 0 || !Double.isFinite(budget)) {
            throw new IllegalArgumentException("Invalid budget.");
        }

        this.budget = budget;
    }

    // Display food items within the customer's budget
    public void displayAffordableFoods(ArrayList<Restaurant> restaurants) {

        System.out.println("\n===== FOOD WITHIN YOUR BUDGET =====");

        for (Restaurant restaurant : restaurants) {

            for (Food food : restaurant.getMenu()) {

                if (food.getPrice() <= budget) {
                    food.displayFood();
                }
            }
        }
    }

    // Add food only if it does not exceed the budget
    public void addFoodWithinBudget(Cart cart, Food food) {

        if (cart == null || food == null) {
            System.out.println("Invalid cart or food item.");
            return;
        }

        double newTotal = cart.calculateTotal() + food.getPrice();

        if (newTotal <= budget) {
            cart.addFood(food);

            System.out.println("Food added successfully!");
            System.out.println("Remaining Budget: Rs. "
                    + (budget - newTotal));

        } else {
            System.out.println("Sorry! This item exceeds your budget.");
        }
    }

    // Calculate remaining budget
    public double getRemainingBudget(Cart cart) {
        return budget - cart.calculateTotal();
    }

    public double getBudget() {
        return budget;
    }
}
