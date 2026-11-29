
import java.util.ArrayList;
import java.util.Scanner;

public class FoodFlow {

    static Scanner input = new Scanner(System.in);

    public static void main(String[] args) {

        ArrayList<Restaurant> restaurants = new ArrayList<>();

        // Create restaurants
        Restaurant r1 = new Restaurant(1, "Burger Hub", "Karachi");
        Restaurant r2 = new Restaurant(2, "Pizza Point", "Karachi");
        Restaurant r3 = new Restaurant(3, "Food Corner", "Karachi");

        // Burger Hub Menu
        r1.addFood(new Food(101, "Zinger Burger", "Burger", 450));
        r1.addFood(new Food(102, "Beef Burger", "Burger", 550));
        r1.addFood(new Food(103, "Chicken Burger", "Burger", 350));
        r1.addFood(new Food(104, "French Fries", "Sides", 180));

        // Pizza Point Menu
        r2.addFood(new Food(201, "Chicken Pizza", "Pizza", 900));
        r2.addFood(new Food(202, "Fajita Pizza", "Pizza", 1100));
        r2.addFood(new Food(203, "Pizza Slice", "Pizza", 250));
        r2.addFood(new Food(204, "Garlic Bread", "Sides", 200));

        // Food Corner Menu
        r3.addFood(new Food(301, "Chicken Sandwich", "Sandwich", 300));
        r3.addFood(new Food(302, "Club Sandwich", "Sandwich", 450));
        r3.addFood(new Food(303, "Chicken Roll", "Roll", 180));
        r3.addFood(new Food(304, "Cold Drink", "Drinks", 100));

        restaurants.add(r1);
        restaurants.add(r2);
        restaurants.add(r3);

        // Create application objects
        Cart cart = new Cart();
        BudgetManager budgetManager = null;
        OrderManager orderManager = new OrderManager();
        FoodSearch foodSearch = new FoodSearch();
        FoodSorter foodSorter = new FoodSorter();

        // Welcome screen
        System.out.println("======================================");
        System.out.println("          WELCOME TO FOODFLOW");
        System.out.println("  Your Budget. Your Food. Your Choice.");
        System.out.println("======================================");

        // Get customer budget
        double budget = readDouble("Enter your food budget (Rs.): ");

        while (budget <= 0) {
            System.out.println("Budget must be greater than zero.");
            budget = readDouble("Enter your food budget (Rs.): ");
        }

        budgetManager = new BudgetManager(budget);

        int choice;

        do {

            System.out.println("\n========== FOODFLOW MENU ==========");
            System.out.println("1. View Affordable Food");
            System.out.println("2. Add Food to Cart");
            System.out.println("3. Remove Food from Cart");
            System.out.println("4. View Cart");
            System.out.println("5. Search Food by ID");
            System.out.println("6. Search Food by Name");
            System.out.println("7. Sort Food by Price");
            System.out.println("8. Sort Food by Name");
            System.out.println("9. Place Order");
            System.out.println("10. Process Next Order");
            System.out.println("11. View Pending Orders");
            System.out.println("0. Exit");
            System.out.println("==================================");

            choice = readInt("Enter your choice: ");

            switch (choice) {

                case 1:
                    budgetManager.displayAffordableFoods(restaurants);
                    break;

                
case 2:
    System.out.print("Enter food IDs to add (comma-separated): ");
    String foodIds = input.nextLine();

    String[] ids = foodIds.split(",");

    for (String id : ids) {

        try {
            int addId = Integer.parseInt(id.trim());

            Food selectedFood = foodSearch.searchById(restaurants, addId);

            if (selectedFood != null) {
                budgetManager.addFoodWithinBudget(cart, selectedFood);
            } else {
                System.out.println("Food ID " + addId + " not found.");
            }

        } catch (NumberFormatException e) {
            System.out.println("Invalid food ID: " + id.trim());
        }
    }

    System.out.printf("Cart Total: Rs. %.2f%n", cart.calculateTotal());
    System.out.printf("Remaining Budget: Rs. %.2f%n",
            budgetManager.getRemainingBudget(cart));
    break;


                case 3:
                int removeId = readInt("Enter food ID to remove: ");

                if (cart.removeFood(removeId)) {
                    System.out.println("Food removed successfully!");
                } else {
                System.out.println("This food item is not in your cart.");
                }

                System.out.printf("Remaining Budget: Rs. %.2f%n",
                budgetManager.getRemainingBudget(cart));
                    break;

                case 4:
                    cart.displayCart();
                    System.out.printf("Remaining Budget: Rs. %.2f%n",
                            budgetManager.getRemainingBudget(cart));
                    break;

                case 5:
                    int searchId = readInt("Enter food ID: ");

                    Food foundById = foodSearch.searchById(restaurants, searchId);

                    if (foundById != null) {
                        System.out.println("Food found:");
                        foundById.displayFood();
                    } else {
                        System.out.println("Food item not found.");
                    }
                    break;

                case 6:
                    System.out.print("Enter food name: ");
                    String name = input.nextLine();

                    Food foundByName = foodSearch.searchByName(restaurants, name);

                    if (foundByName != null) {
                        System.out.println("Food found:");
                        foundByName.displayFood();
                    } else {
                        System.out.println("Food item not found.");
                    }
                    break;

                case 7:
                    foodSorter.sortByPrice(restaurants);
                    break;

                case 8:
                    foodSorter.sortByName(restaurants);
                    break;

                case 9:
                    if (cart.calculateTotal() <= 0) {
                        System.out.println("Your cart is empty. Add food first.");
                    } else {
                        System.out.print("Enter customer name: ");
                        String customerName = input.nextLine();

                        if (customerName.trim().isEmpty()) {
                            System.out.println("Customer name cannot be empty.");
                        } else {
                            orderManager.placeOrder(customerName, cart);
                            cart = new Cart();
                        }
                    }
                    break;

                case 10:
                    orderManager.processNextOrder();
                    break;

                case 11:
                    orderManager.displayPendingOrders();
                    break;

                case 0:
                    System.out.println("\nThank you for using FoodFlow!");
                    break;

                default:
                    System.out.println("Invalid choice. Please try again.");
            }

        } while (choice != 0);

        input.close();
    }

    // Read integer input safely
    public static int readInt(String message) {

        while (true) {
            try {
                System.out.print(message);
                return Integer.parseInt(input.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    // Read decimal input safely
    public static double readDouble(String message) {

        while (true) {
            try {
                System.out.print(message);
                double value = Double.parseDouble(input.nextLine());

                if (Double.isFinite(value)) {
                    return value;
                }

                System.out.println("Please enter a valid amount.");
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid amount.");
            }
        }
    }
}
