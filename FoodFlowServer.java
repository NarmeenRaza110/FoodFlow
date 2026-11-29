
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;

import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class FoodFlowServer {

    private static ArrayList<Restaurant> restaurants;
    private static OrderManager orderManager;

    public static void main(String[] args) throws Exception {

        createFoodData();
        orderManager = new OrderManager();

        HttpServer server = HttpServer.create(
            new InetSocketAddress(8080), 0
        );

        server.createContext("/api/foods", FoodFlowServer::getFoods);
        server.createContext("/api/order/status", FoodFlowServer::updateStatus);
        server.createContext("/api/order", FoodFlowServer::placeOrder);
        server.createContext("/api/track", FoodFlowServer::trackOrder);
        server.createContext("/", FoodFlowServer::serveWebsite);

        server.setExecutor(null);
        server.start();

        System.out.println("FoodFlow server started!");
        System.out.println("Open http://localhost:8080");
    }

    // Create restaurant and food data
    private static void createFoodData() {

        restaurants = new ArrayList<>();

        Restaurant burgerHub =
            new Restaurant(1, "Burger Hub", "Karachi");

        burgerHub.addFood(new Food(101, "Zinger Burger", "Burger", 450));
        burgerHub.addFood(new Food(102, "Beef Burger", "Burger", 550));
        burgerHub.addFood(new Food(103, "Chicken Burger", "Burger", 350));
        burgerHub.addFood(new Food(104, "French Fries", "Sides", 180));

        Restaurant pizzaPoint =
            new Restaurant(2, "Pizza Point", "Karachi");

        pizzaPoint.addFood(new Food(201, "Chicken Pizza", "Pizza", 900));
        pizzaPoint.addFood(new Food(202, "Fajita Pizza", "Pizza", 1100));
        pizzaPoint.addFood(new Food(203, "Pizza Slice", "Pizza", 250));
        pizzaPoint.addFood(new Food(204, "Garlic Bread", "Sides", 200));

        Restaurant foodCorner =
            new Restaurant(3, "Food Corner", "Karachi");

        foodCorner.addFood(new Food(301, "Chicken Sandwich", "Sandwich", 300));
        foodCorner.addFood(new Food(302, "Club Sandwich", "Sandwich", 450));
        foodCorner.addFood(new Food(303, "Chicken Roll", "Roll", 180));
        foodCorner.addFood(new Food(304, "Cold Drink", "Drinks", 100));

        Restaurant dailyBites =
            new Restaurant(4, "Daily Bites", "Karachi");

        dailyBites.addFood(new Food(305, "Chicken Alfredo Pasta", "Pasta", 650));
        dailyBites.addFood(new Food(306, "Creamy Mac and Cheese", "Pasta", 550));
        dailyBites.addFood(new Food(307, "Chicken Biryani", "Rice", 380));
        dailyBites.addFood(new Food(308, "Beef Biryani", "Rice", 480));
        dailyBites.addFood(new Food(309, "Chicken Wrap", "Wrap", 320));
        dailyBites.addFood(new Food(310, "Crispy Nuggets", "Sides", 350));
        dailyBites.addFood(new Food(311, "Chocolate Brownie", "Dessert", 220));
        dailyBites.addFood(new Food(312, "Chocolate Shake", "Drinks", 280));

        restaurants.add(burgerHub);
        restaurants.add(pizzaPoint);
        restaurants.add(foodCorner);
        restaurants.add(dailyBites);
    }

    private static ArrayList<Food> getAllFoods() {

        ArrayList<Food> allFoods = new ArrayList<>();

        for (Restaurant restaurant : restaurants) {
            allFoods.addAll(restaurant.getMenu());
        }

        return allFoods;
    }

    // GET /api/foods
    private static void getFoods(HttpExchange exchange) throws IOException {

        if (!exchange.getRequestMethod().equalsIgnoreCase("GET")) {
            send(exchange, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }

        String query = exchange.getRequestURI().getRawQuery();
        double budget = 0;

        if (query != null && query.contains("budget=")) {
            Map<String, String> params = parseForm(query);

            try {
                budget = Double.parseDouble(params.get("budget"));
            } catch (Exception ignored) {
                budget = 0;
            }
        }

        StringBuilder json = new StringBuilder("[");
        boolean first = true;

        for (Restaurant restaurant : restaurants) {

            for (Food food : restaurant.getMenu()) {

                if (budget > 0 && food.getPrice() > budget) {
                    continue;
                }

                if (!first) {
                    json.append(",");
                }

                first = false;

                json.append("{")
                    .append("\"id\":").append(food.getId()).append(",")
                    .append("\"name\":\"").append(escape(food.getName())).append("\",")
                    .append("\"category\":\"").append(escape(food.getCategory())).append("\",")
                    .append("\"price\":").append(food.getPrice())
                    .append("}");
            }
        }

        json.append("]");

        send(exchange, 200, json.toString());
    }

    // POST /api/order
    private static void placeOrder(HttpExchange exchange) throws IOException {

        if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
            send(exchange, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }

        Map<String, String> params = parseForm(
            new String(
                exchange.getRequestBody().readAllBytes(),
                StandardCharsets.UTF_8
            )
        );

        try {

            String name = params.getOrDefault("customer", "").trim();
            String phone = params.getOrDefault("phone", "").trim();
            String address = params.getOrDefault("address", "").trim();
            String area = params.getOrDefault("area", "").trim();
            String ids = params.getOrDefault("ids", "");

            double budget = Double.parseDouble(
                params.getOrDefault("budget", "0")
            );

            if (name.isEmpty() || phone.isEmpty()
                    || address.isEmpty() || area.isEmpty()) {
                throw new IllegalArgumentException(
                    "Please provide your name, phone, address and area."
                );
            }

            if (!phone.matches("[0-9+ -]{7,20}")) {
                throw new IllegalArgumentException(
                    "Please enter a valid phone number."
                );
            }

            if (ids.trim().isEmpty()) {
                throw new IllegalArgumentException("Your cart is empty.");
            }

            Cart cart = new Cart();

            double total = 0;

            String[] foodIds = ids.split(",");

            for (String idText : foodIds) {

                int id = Integer.parseInt(idText.trim());
                Food selectedFood = null;

                for (Food food : getAllFoods()) {
                    if (food.getId() == id) {
                        selectedFood = food;
                        break;
                    }
                }

                if (selectedFood == null) {
                    throw new IllegalArgumentException(
                        "Invalid food item: " + id
                    );
                }

                cart.addFood(selectedFood);
                total += selectedFood.getPrice();
            }

            if (budget > 0 && total > budget) {
                throw new IllegalArgumentException(
                    "Your order exceeds your selected budget."
                );
            }

            Customer customer = new Customer(
                0, name, phone, address, area
            );

            Order order = orderManager.placeOrder(customer, cart);

            String json = "{"
                + "\"orderId\":" + order.getOrderId() + ","
                + "\"total\":" + order.getTotalAmount() + ","
                + "\"status\":\"" + escape(order.getStatus()) + "\","
                + "\"message\":\"Order placed successfully\""
                + "}";

            send(exchange, 200, json);

        } catch (Exception error) {

            String message = error.getMessage();

            if (message == null) {
                message = "Unable to place order.";
            }

            send(exchange, 400,
                "{\"error\":\"" + escape(message) + "\"}");
        }
    }

    // GET /api/track?id=1
    private static void trackOrder(HttpExchange exchange) throws IOException {

        if (!exchange.getRequestMethod().equalsIgnoreCase("GET")) {
            send(exchange, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }

        Map<String, String> params = parseForm(
            exchange.getRequestURI().getRawQuery() == null
                ? ""
                : exchange.getRequestURI().getRawQuery()
        );

        try {

            int orderId = Integer.parseInt(params.get("id"));
            Order order = orderManager.findOrderById(orderId);

            if (order == null) {
                send(exchange, 404, "{\"error\":\"Order not found\"}");
                return;
            }

            Rider rider = order.getRider();

            StringBuilder history = new StringBuilder("[");

            for (int i = 0; i < order.getStatusHistory().size(); i++) {

                if (i > 0) {
                    history.append(",");
                }

                history.append("\"")
                    .append(escape(order.getStatusHistory().get(i)))
                    .append("\"");
            }

            history.append("]");

            String json = "{"
                + "\"orderId\":" + order.getOrderId() + ","
                + "\"customer\":\"" + escape(order.getCustomerName()) + "\","
                + "\"address\":\"" + escape(order.getDeliveryAddress()) + "\","
                + "\"area\":\"" + escape(order.getArea()) + "\","
                + "\"total\":" + order.getTotalAmount() + ","
                + "\"status\":\"" + escape(order.getStatus()) + "\","
                + "\"route\":\"" + escape(order.getDeliveryRoute()) + "\","
                + "\"distance\":" + order.getRouteDistance() + ","
                + "\"rider\":\""
                + escape(rider == null ? "Waiting for available rider" : rider.getName())
                + "\","
                + "\"riderPhone\":\""
                + escape(rider == null ? "" : rider.getPhone())
                + "\","
                + "\"history\":" + history
                + "}";

            send(exchange, 200, json);

        } catch (Exception error) {
            send(exchange, 400, "{\"error\":\"Please provide a valid order ID.\"}");
        }
    }

    // POST /api/order/status
    private static void updateStatus(HttpExchange exchange) throws IOException {

        if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
            send(exchange, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }

        Map<String, String> params = parseForm(
            new String(
                exchange.getRequestBody().readAllBytes(),
                StandardCharsets.UTF_8
            )
        );

        try {

            int orderId = Integer.parseInt(params.get("orderId"));
            String status = params.get("status");

            boolean updated = orderManager.updateOrderStatus(
                orderId, status
            );

            if (!updated) {
                send(exchange, 400,
                    "{\"error\":\"Order or status is invalid.\"}");
                return;
            }

            send(exchange, 200,
                "{\"message\":\"Order status updated successfully.\"}");

        } catch (Exception error) {
            send(exchange, 400,
                "{\"error\":\"Please provide a valid order ID and status.\"}");
        }
    }

    // Serve website files
    private static void serveWebsite(HttpExchange exchange) throws IOException {

        String requestedPath = exchange.getRequestURI().getPath();

        if (requestedPath.equals("/")) {
            requestedPath = "/index.html";
        }

        Path root = Path.of("web").toAbsolutePath().normalize();
        Path file = root.resolve(requestedPath.substring(1)).normalize();

        if (!file.startsWith(root) || !Files.exists(file)
                || Files.isDirectory(file)) {
            send(exchange, 404, "Page not found");
            return;
        }

        String contentType = "text/plain";

        if (requestedPath.endsWith(".html")) {
            contentType = "text/html; charset=UTF-8";
        } else if (requestedPath.endsWith(".css")) {
            contentType = "text/css; charset=UTF-8";
        } else if (requestedPath.endsWith(".js")) {
            contentType = "application/javascript; charset=UTF-8";
        } else if (requestedPath.endsWith(".png")) {
            contentType = "image/png";
        } else if (requestedPath.endsWith(".jpg")
                || requestedPath.endsWith(".jpeg")) {
            contentType = "image/jpeg";
        } else if (requestedPath.endsWith(".svg")) {
            contentType = "image/svg+xml";
        } else if (requestedPath.endsWith(".ico")) {
            contentType = "image/x-icon";
        }

        byte[] data = Files.readAllBytes(file);

        exchange.getResponseHeaders().set(
            "Content-Type", contentType
        );

        exchange.sendResponseHeaders(200, data.length);
        exchange.getResponseBody().write(data);
        exchange.close();
    }

    // Read URL-encoded form data
    private static Map<String, String> parseForm(String body)
            throws IOException {

        Map<String, String> values = new HashMap<>();

        if (body == null || body.isEmpty()) {
            return values;
        }

        for (String pair : body.split("&")) {

            String[] parts = pair.split("=", 2);

            String key = URLDecoder.decode(
                parts[0], StandardCharsets.UTF_8
            );

            String value = parts.length > 1
                ? URLDecoder.decode(parts[1], StandardCharsets.UTF_8)
                : "";

            values.put(key, value);
        }

        return values;
    }

    private static String escape(String value) {

        if (value == null) {
            return "";
        }

        return value
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r")
            .replace("\t", "\\t");
    }

    private static void send(
            HttpExchange exchange, int status, String response)
            throws IOException {

        byte[] data = response.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
            "Content-Type", "application/json; charset=UTF-8"
        );

        exchange.getResponseHeaders().set(
            "Access-Control-Allow-Origin", "*"
        );

        exchange.sendResponseHeaders(status, data.length);
        exchange.getResponseBody().write(data);
        exchange.close();
    }
}
