
public class Food {

    private int id;
    private String name;
    private String category;
    private double price;

    public Food(int id, String name, String category, double price) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public double getPrice() {
        return price;
    }

    public void displayFood() {
        System.out.printf("%-6d %-22s %-15s Rs. %.2f%n",
                id, name, category, price);
    }
}
