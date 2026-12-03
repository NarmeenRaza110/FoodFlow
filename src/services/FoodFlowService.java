package services;

import data.SampleData;
import graph.DeliveryGraph;
import graph.Dijkstra;
import models.FoodItem;
import models.Order;
import models.Restaurant;
import models.Rider;
import structures.CustomHashTable;
import structures.CustomQueue;
import structures.CustomStack;
import trees.AVLTree;
import trees.BinarySearchTree;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.*;

public class FoodFlowService {
    private final ArrayList<Restaurant> restaurants;
    private final ArrayList<Rider> riders;
    private final DeliveryGraph deliveryGraph;
    private final HashMap<String, Order> orderMap;
    private final CustomHashTable<String, Order> orderHashTable;
    private final CustomQueue<Order> pendingQueue;
    private final CustomStack<String> adminActionStack;
    private final BinarySearchTree priceBst;
    private final AVLTree priceAvl;
    private int nextOrderNum = 101;
    private int nextFoodId = 600;

    public FoodFlowService() {
        this.restaurants = SampleData.createRestaurants();
        this.riders = SampleData.createRiders();
        this.deliveryGraph = SampleData.createKarachiGraph();
        this.orderMap = new HashMap<>();
        this.orderHashTable = new CustomHashTable<>(11);
        this.pendingQueue = new CustomQueue<>();
        this.adminActionStack = new CustomStack<>();
        this.priceBst = new BinarySearchTree();
        this.priceAvl = new AVLTree();

        // Index all food prices in both BST and AVL
        for (FoodItem item : getAllFoods()) {
            priceBst.insert(item.getPrice(), item.getName());
            priceAvl.insert(item.getPrice(), item.getName());
        }

        // Seed 2 sample orders
        seedSampleOrders();
    }

    private void seedSampleOrders() {
        List<FoodItem> all = getAllFoods();
        if (all.size() >= 3) {
            placeOrder("Ahsan Raza", "0300-5551234", "Street 12, Phase 6, DHA", "DHA",
                List.of(all.get(0).getId(), all.get(4).getId()), 2000);
            placeOrder("Sara Malik", "0321-4449876", "Block 4, Clifton", "Clifton",
                List.of(all.get(8).getId()), 2000);
        }
    }

    public ArrayList<Restaurant> getRestaurants() { return restaurants; }
    public ArrayList<Rider> getRiders() { return riders; }
    public DeliveryGraph getDeliveryGraph() { return deliveryGraph; }
    public CustomHashTable<String, Order> getOrderHashTable() { return orderHashTable; }
    public CustomQueue<Order> getPendingQueue() { return pendingQueue; }
    public BinarySearchTree getPriceBst() { return priceBst; }
    public AVLTree getPriceAvl() { return priceAvl; }

    public ArrayList<FoodItem> getAllFoods() {
        ArrayList<FoodItem> all = new ArrayList<>();
        for (Restaurant r : restaurants) {
            all.addAll(r.getMenu());
        }
        return all;
    }

    public synchronized Order placeOrder(String customer, String phone, String address, String area,
                                         List<Integer> foodIds, double budget) {
        if (customer == null || customer.isBlank() || phone == null || phone.isBlank()
                || address == null || address.isBlank() || area == null || area.isBlank()) {
            throw new IllegalArgumentException("Customer name, phone, address, and area are required.");
        }

        List<FoodItem> allFoods = getAllFoods();
        List<FoodItem> selected = new ArrayList<>();
        double total = 0;

        for (Integer id : foodIds) {
            for (FoodItem f : allFoods) {
                if (f.getId() == id) {
                    selected.add(f);
                    total += f.getPrice();
                    break;
                }
            }
        }

        if (selected.isEmpty()) {
            throw new IllegalArgumentException("Your cart is empty.");
        }

        if (budget > 0 && total > budget) {
            throw new IllegalArgumentException("Order total (PKR " + (int) total + ") exceeds your budget (PKR " + (int) budget + ").");
        }

        int numId = nextOrderNum++;
        String orderId = "FF-" + numId;
        Dijkstra.RouteResult route = Dijkstra.shortestPath(deliveryGraph, "FoodFlow Hub", area);

        Order order = new Order(orderId, numId, customer.trim(), phone.trim(), address.trim(), area.trim(),
            selected, total, route.path, Math.max(1, route.totalDistance));

        orderMap.put(orderId, order);
        orderHashTable.put(orderId, order);
        pendingQueue.enqueue(order);
        persistOrder(order);
        return order;
    }

    public synchronized Order getOrder(String orderId) {
        if (orderId == null) return null;
        Order o = orderHashTable.get(orderId.trim().toUpperCase());
        if (o == null) {
            o = orderMap.get(orderId.trim().toUpperCase());
        }
        return o;
    }

    public synchronized List<Order> getAllOrders() {
        return new ArrayList<>(orderMap.values());
    }

    public synchronized Order processNextPendingOrder() {
        if (pendingQueue.isEmpty()) {
            return null;
        }
        Order order = pendingQueue.dequeue();
        if ("Placed".equals(order.getStatus())) {
            order.setStatus("Confirmed");
            assignAvailableRider(order);
            adminActionStack.push("Processed " + order.getOrderId());
        }
        return order;
    }

    public synchronized void assignAvailableRider(Order order) {
        for (Rider r : riders) {
            if (r.isAvailable()) {
                r.setAvailable(false);
                order.assignRider(r);
                return;
            }
        }
    }

    public synchronized Order updateOrderStatus(String orderId, String newStatus) {
        Order order = getOrder(orderId);
        if (order == null) {
            throw new IllegalArgumentException("Order not found: " + orderId);
        }
        if ("Confirmed".equals(newStatus) && order.getRiderId() == -1) {
            assignAvailableRider(order);
        }
        order.setStatus(newStatus);
        if ("Delivered".equals(newStatus) && order.getRiderId() != -1) {
            for (Rider r : riders) {
                if (r.getId() == order.getRiderId()) {
                    r.setAvailable(true);
                    break;
                }
            }
        }
        adminActionStack.push("Updated " + order.getOrderId() + " -> " + newStatus);
        return order;
    }

    public synchronized FoodItem addFoodItem(int restaurantId, String name, String description,
                                             String category, double price, String imageUrl) {
        for (Restaurant r : restaurants) {
            if (r.getId() == restaurantId) {
                FoodItem item = new FoodItem(nextFoodId++, name, description, category, price,
                    r.getId(), r.getName(),
                    (imageUrl == null || imageUrl.isBlank())
                        ? "https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=600"
                        : imageUrl);
                r.addFoodItem(item);
                priceBst.insert(price, name);
                priceAvl.insert(price, name);
                return item;
            }
        }
        throw new IllegalArgumentException("Restaurant not found.");
    }

    public synchronized boolean deleteFoodItem(int foodId) {
        for (Restaurant r : restaurants) {
            if (r.removeFoodItem(foodId)) {
                return true;
            }
        }
        return false;
    }

    private void persistOrder(Order order) {
        try {
            Path storageDir = Paths.get("storage");
            Files.createDirectories(storageDir);
            Path file = storageDir.resolve("orders.txt");
            String line = String.format("%s | %s | %s | %s | PKR %.0f | %s%n",
                order.getOrderId(), order.getCustomerName(), order.getArea(),
                order.getStatus(), order.getTotal(), String.join(" -> ", order.getRoute()));
            Files.writeString(file, line, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException ignored) {
        }
    }
}
