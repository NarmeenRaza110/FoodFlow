package data;

import graph.DeliveryGraph;
import models.FoodItem;
import models.Restaurant;
import models.Rider;

import java.util.ArrayList;

public class SampleData {

    public static ArrayList<Restaurant> createRestaurants() {
        ArrayList<Restaurant> restaurants = new ArrayList<>();

        Restaurant karachiBiryani = new Restaurant(1, "Karachi Biryani House", "Karachi", "Saddar", 4.8, "25-35 min",
            "https://images.unsplash.com/photo-1563379091339-03b21ab4a4f8?w=800");
        karachiBiryani.addFoodItem(new FoodItem(101, "Special Chicken Biryani", "Fragrant basmati rice layered with spiced chicken and saffron.", "Biryani", 420, 1, "Karachi Biryani House",
            "https://images.unsplash.com/photo-1563379091339-03b21ab4a4f8?w=600"));
        karachiBiryani.addFoodItem(new FoodItem(102, "Beef Dum Biryani", "Slow-cooked tender beef biryani with caramelized onions.", "Biryani", 520, 1, "Karachi Biryani House",
            "https://images.unsplash.com/photo-1589302168068-964664d93dc0?w=600"));
        karachiBiryani.addFoodItem(new FoodItem(103, "Chicken Pulao", "Lightly spiced aromatic yakhni pulao.", "Biryani", 360, 1, "Karachi Biryani House",
            "https://images.unsplash.com/photo-1633945274405-b6c8069047b0?w=600"));
        karachiBiryani.addFoodItem(new FoodItem(104, "Mint Raita & Salad", "Fresh yogurt raita with mint and cucumber.", "Sides", 90, 1, "Karachi Biryani House",
            "https://images.unsplash.com/photo-1512621776951-a57141f2eefd?w=600"));

        Restaurant burgerLab = new Restaurant(2, "Burger Hub", "Karachi", "DHA", 4.7, "20-30 min",
            "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=800");
        burgerLab.addFoodItem(new FoodItem(201, "Crispy Zinger Burger", "Crunchy fried chicken fillet with spicy mayo and lettuce.", "Burgers", 480, 2, "Burger Hub",
            "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=600"));
        burgerLab.addFoodItem(new FoodItem(202, "Double Smash Beef Burger", "Juicy double beef patty with melted cheddar.", "Burgers", 680, 2, "Burger Hub",
            "https://images.unsplash.com/photo-1550547660-d9450f859349?w=600"));
        burgerLab.addFoodItem(new FoodItem(203, "Loaded Masala Fries", "Crispy golden fries topped with cheese and jalapenos.", "Fries", 260, 2, "Burger Hub",
            "https://images.unsplash.com/photo-1573080496219-bb080dd4f877?w=600"));
        burgerLab.addFoodItem(new FoodItem(204, "Classic Club Sandwich", "Triple-decker grilled chicken and egg club sandwich.", "Sandwiches", 450, 2, "Burger Hub",
            "https://images.unsplash.com/photo-1528735602780-2552fd46c7af?w=600"));

        Restaurant karahiDarbar = new Restaurant(3, "Karahi Darbar", "Karachi", "Gulshan", 4.9, "30-40 min",
            "https://images.unsplash.com/photo-1603894584373-5ac82b2ae398?w=800");
        karahiDarbar.addFoodItem(new FoodItem(301, "Chicken Karahi (Half)", "Traditional wok-cooked chicken with tomatoes and ginger.", "Karahi", 1150, 3, "Karahi Darbar",
            "https://images.unsplash.com/photo-1603894584373-5ac82b2ae398?w=600"));
        karahiDarbar.addFoodItem(new FoodItem(302, "Seekh Kabab Platter", "Charcoal-grilled minced beef kababs with chutney.", "BBQ", 620, 3, "Karahi Darbar",
            "https://images.unsplash.com/photo-1599487488170-d11ec9c172f0?w=600"));
        karahiDarbar.addFoodItem(new FoodItem(303, "Chicken Malai Boti", "Creamy marinated chicken cubes grilled to perfection.", "BBQ", 580, 3, "Karahi Darbar",
            "https://images.unsplash.com/photo-1555939594-58d7cb561ad1?w=600"));
        karahiDarbar.addFoodItem(new FoodItem(304, "Garlic Naan", "Fresh tandoori naan brushed with garlic butter.", "Sides", 80, 3, "Karahi Darbar",
            "https://images.unsplash.com/photo-1565557623262-b51c2513a641?w=600"));

        Restaurant pizzaPoint = new Restaurant(4, "Pizza Point", "Karachi", "Clifton", 4.6, "25-35 min",
            "https://images.unsplash.com/photo-1565299624946-b28f40a0ae38?w=800");
        pizzaPoint.addFoodItem(new FoodItem(401, "Chicken Fajita Pizza (M)", "Loaded with spiced fajita chicken, peppers, and mozzarella.", "Pizza", 980, 4, "Pizza Point",
            "https://images.unsplash.com/photo-1565299624946-b28f40a0ae38?w=600"));
        pizzaPoint.addFoodItem(new FoodItem(402, "Pepperoni Feast Pizza (M)", "Classic beef pepperoni with rich marinara sauce.", "Pizza", 1100, 4, "Pizza Point",
            "https://images.unsplash.com/photo-1628840042765-356cda07504e?w=600"));
        pizzaPoint.addFoodItem(new FoodItem(403, "Cheesy Garlic Bread", "Toasted baguette slices with mozzarella and herbs.", "Sides", 290, 4, "Pizza Point",
            "https://images.unsplash.com/photo-1619535860434-ba1d8fa12536?w=600"));
        pizzaPoint.addFoodItem(new FoodItem(404, "Single Pizza Slice", "Hot cheesy slice for quick cravings.", "Pizza", 250, 4, "Pizza Point",
            "https://images.unsplash.com/photo-1513104890138-7c749659a591?w=600"));

        Restaurant wrapStation = new Restaurant(5, "Shawarma & Wrap Co.", "Karachi", "Bahadurabad", 4.7, "15-25 min",
            "https://images.unsplash.com/photo-1529006557810-274b9b2fc783?w=800");
        wrapStation.addFoodItem(new FoodItem(501, "Arabic Chicken Shawarma", "Tender grilled chicken wrapped in pita with garlic sauce.", "Shawarma", 280, 5, "Shawarma & Wrap Co.",
            "https://images.unsplash.com/photo-1529006557810-274b9b2fc783?w=600"));
        wrapStation.addFoodItem(new FoodItem(502, "Zinger Paratha Roll", "Crispy zinger strips rolled in flaky paratha.", "Shawarma", 320, 5, "Shawarma & Wrap Co.",
            "https://images.unsplash.com/photo-1626700051175-6818013e1d4f?w=600"));
        wrapStation.addFoodItem(new FoodItem(503, "Fresh Lime Soda", "Chilled sparkling lime drink.", "Drinks", 140, 5, "Shawarma & Wrap Co.",
            "https://images.unsplash.com/photo-1513558161293-cdaf765ed2fd?w=600"));
        wrapStation.addFoodItem(new FoodItem(504, "Belgian Chocolate Shake", "Thick creamy chocolate milkshake.", "Drinks", 320, 5, "Shawarma & Wrap Co.",
            "https://images.unsplash.com/photo-1572490122747-3968b75cc699?w=600"));

        restaurants.add(karachiBiryani);
        restaurants.add(burgerLab);
        restaurants.add(karahiDarbar);
        restaurants.add(pizzaPoint);
        restaurants.add(wrapStation);
        return restaurants;
    }

    public static ArrayList<Rider> createRiders() {
        ArrayList<Rider> riders = new ArrayList<>();
        riders.add(new Rider(1, "Ahmed Khan", "0300-1122334", "Honda 125", true, "FoodFlow Hub"));
        riders.add(new Rider(2, "Bilal Raza", "0321-9988776", "Suzuki 110", true, "Saddar"));
        riders.add(new Rider(3, "Usman Ali", "0333-4455667", "Honda 70", true, "DHA"));
        riders.add(new Rider(4, "Hamza Sheikh", "0345-7766554", "Yamaha YBR", true, "Gulshan"));
        riders.add(new Rider(5, "Saad Siddiqui", "0312-3344556", "Honda 125", true, "Clifton"));
        return riders;
    }

    public static DeliveryGraph createKarachiGraph() {
        DeliveryGraph graph = new DeliveryGraph();
        graph.addEdge("FoodFlow Hub", "Saddar", 3);
        graph.addEdge("FoodFlow Hub", "Bahadurabad", 4);
        graph.addEdge("FoodFlow Hub", "Gulshan", 6);
        graph.addEdge("Saddar", "Clifton", 5);
        graph.addEdge("Saddar", "Bahadurabad", 4);
        graph.addEdge("Clifton", "DHA", 3);
        graph.addEdge("Bahadurabad", "Gulshan", 4);
        graph.addEdge("DHA", "Bahadurabad", 7);
        return graph;
    }
}
