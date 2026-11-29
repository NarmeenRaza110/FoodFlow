
import java.util.LinkedList;
import java.util.Iterator;

public class Cart {

    private LinkedList<Food> items;

    public Cart() {
        items = new LinkedList<>();
    }

    public void addFood(Food food) {
        if (food != null) {
            items.add(food);
        }
    }

    public boolean removeFood(int foodId) {

    Iterator<Food> iterator = items.iterator();

    while (iterator.hasNext()) {
        Food food = iterator.next();

        if (food.getId() == foodId) {
            iterator.remove();
            return true;
        }
    }

    return false;
}

    public double calculateTotal() {
        double total = 0;

        for (Food food : items) {
            total += food.getPrice();
        }

        return total;
    }

    public LinkedList<Food> getItems() {
        return new LinkedList<>(items);
    }

    public void displayCart() {

        if (items.isEmpty()) {
            System.out.println("Your cart is empty.");
            return;
        }

        System.out.println("\n========== YOUR CART ==========");

        for (Food food : items) {
            food.displayFood();
        }

        System.out.printf("Total: Rs. %.2f%n", calculateTotal());
    }
}
