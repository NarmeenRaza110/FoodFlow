package server;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import compression.HuffmanCoding;
import graph.DeliveryGraph;
import graph.Dijkstra;
import graph.MinimumSpanningTree;
import models.FoodItem;
import models.Order;
import models.Restaurant;
import models.Rider;
import services.FoodFlowService;
import sorting.ExternalSort;
import sorting.SortResult;
import sorting.SortingAlgorithms;
import utils.JsonUtil;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

public class FoodFlowServer {
    private static final FoodFlowService service = new FoodFlowService();
    private static final Path FRONTEND_ROOT = Paths.get("frontend").toAbsolutePath().normalize();

    public static void main(String[] args) throws IOException {
        int port = 8080;
        HttpServer server = HttpServer.create(new InetSocketAddress("0.0.0.0", port), 0);

        server.createContext("/api/foods", FoodFlowServer::handleFoods);
        server.createContext("/api/restaurants", FoodFlowServer::handleRestaurants);
        server.createContext("/api/order/status", FoodFlowServer::handleOrderStatus);
        server.createContext("/api/order/process", FoodFlowServer::handleProcessOrder);
        server.createContext("/api/order", FoodFlowServer::handlePlaceOrder);
        server.createContext("/api/orders", FoodFlowServer::handleAllOrders);
        server.createContext("/api/track", FoodFlowServer::handleTrackOrder);
        server.createContext("/api/riders", FoodFlowServer::handleRiders);
        server.createContext("/api/route", FoodFlowServer::handleRoute);
        server.createContext("/api/mst", FoodFlowServer::handleMst);
        server.createContext("/api/sort", FoodFlowServer::handleSort);
        server.createContext("/api/dsa/tree", FoodFlowServer::handleTrees);
        server.createContext("/api/dsa/hashtable", FoodFlowServer::handleHashTable);
        server.createContext("/api/huffman", FoodFlowServer::handleHuffman);
        server.createContext("/api/admin/food", FoodFlowServer::handleAdminFood);
        server.createContext("/", FoodFlowServer::handleStatic);

        server.setExecutor(null);
        server.start();
        System.out.println("FoodFlow Java Server started on http://0.0.0.0:" + port);
    }

    private static void handleFoods(HttpExchange ex) throws IOException {
        if (handleCorsPreflight(ex)) return;
        Map<String, String> q = parseForm(ex.getRequestURI().getRawQuery());
        double budget = parseDouble(q.get("budget"), 0);
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (FoodItem f : service.getAllFoods()) {
            if (budget > 0 && f.getPrice() > budget) continue;
            if (!first) sb.append(",");
            first = false;
            sb.append(foodToJson(f));
        }
        sb.append("]");
        sendJson(ex, 200, sb.toString());
    }

    private static void handleRestaurants(HttpExchange ex) throws IOException {
        if (handleCorsPreflight(ex)) return;
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (Restaurant r : service.getRestaurants()) {
            if (!first) sb.append(",");
            first = false;
            sb.append("{")
              .append("\"id\":").append(r.getId()).append(",")
              .append("\"name\":").append(JsonUtil.q(r.getName())).append(",")
              .append("\"city\":").append(JsonUtil.q(r.getCity())).append(",")
              .append("\"area\":").append(JsonUtil.q(r.getArea())).append(",")
              .append("\"rating\":").append(r.getRating()).append(",")
              .append("\"deliveryTime\":").append(JsonUtil.q(r.getDeliveryTime())).append(",")
              .append("\"imageUrl\":").append(JsonUtil.q(r.getImageUrl())).append(",")
              .append("\"menuCount\":").append(r.getMenu().size())
              .append("}");
        }
        sb.append("]");
        sendJson(ex, 200, sb.toString());
    }

    private static void handlePlaceOrder(HttpExchange ex) throws IOException {
        if (handleCorsPreflight(ex)) return;
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
            sendJson(ex, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }
        Map<String, String> p = parseForm(readBody(ex));
        try {
            List<Integer> ids = new ArrayList<>();
            for (String s : p.getOrDefault("ids", "").split(",")) {
                if (!s.isBlank()) ids.add(Integer.parseInt(s.trim()));
            }
            double budget = parseDouble(p.get("budget"), 0);
            Order order = service.placeOrder(
                p.get("customer"), p.get("phone"), p.get("address"), p.get("area"), ids, budget
            );
            sendJson(ex, 200, orderToJson(order));
        } catch (Exception e) {
            sendJson(ex, 400, "{\"error\":" + JsonUtil.q(e.getMessage()) + "}");
        }
    }

    private static void handleTrackOrder(HttpExchange ex) throws IOException {
        if (handleCorsPreflight(ex)) return;
        Map<String, String> q = parseForm(ex.getRequestURI().getRawQuery());
        Order order = service.getOrder(q.get("id"));
        if (order == null) {
            sendJson(ex, 404, "{\"error\":\"Order not found\"}");
            return;
        }
        sendJson(ex, 200, orderToJson(order));
    }

    private static void handleAllOrders(HttpExchange ex) throws IOException {
        if (handleCorsPreflight(ex)) return;
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (Order o : service.getAllOrders()) {
            if (!first) sb.append(",");
            first = false;
            sb.append(orderToJson(o));
        }
        sb.append("]");
        sendJson(ex, 200, sb.toString());
    }

    private static void handleProcessOrder(HttpExchange ex) throws IOException {
        if (handleCorsPreflight(ex)) return;
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
            sendJson(ex, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }
        Order processed = service.processNextPendingOrder();
        if (processed == null) {
            sendJson(ex, 404, "{\"error\":\"No pending orders in queue.\"}");
            return;
        }
        sendJson(ex, 200, orderToJson(processed));
    }

    private static void handleOrderStatus(HttpExchange ex) throws IOException {
        if (handleCorsPreflight(ex)) return;
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
            sendJson(ex, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }
        Map<String, String> p = parseForm(readBody(ex));
        try {
            Order updated = service.updateOrderStatus(p.get("id"), p.get("status"));
            sendJson(ex, 200, orderToJson(updated));
        } catch (Exception e) {
            sendJson(ex, 400, "{\"error\":" + JsonUtil.q(e.getMessage()) + "}");
        }
    }

    private static void handleRiders(HttpExchange ex) throws IOException {
        if (handleCorsPreflight(ex)) return;
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (Rider r : service.getRiders()) {
            if (!first) sb.append(",");
            first = false;
            sb.append("{")
              .append("\"id\":").append(r.getId()).append(",")
              .append("\"name\":").append(JsonUtil.q(r.getName())).append(",")
              .append("\"phone\":").append(JsonUtil.q(r.getPhone())).append(",")
              .append("\"vehicle\":").append(JsonUtil.q(r.getVehicle())).append(",")
              .append("\"available\":").append(r.isAvailable()).append(",")
              .append("\"currentArea\":").append(JsonUtil.q(r.getCurrentArea()))
              .append("}");
        }
        sb.append("]");
        sendJson(ex, 200, sb.toString());
    }

    private static void handleRoute(HttpExchange ex) throws IOException {
        if (handleCorsPreflight(ex)) return;
        Map<String, String> q = parseForm(ex.getRequestURI().getRawQuery());
        String source = q.getOrDefault("source", "FoodFlow Hub");
        String area = q.getOrDefault("area", "DHA");
        Dijkstra.RouteResult res = Dijkstra.shortestPath(service.getDeliveryGraph(), source, area);
        String json = "{"
            + "\"source\":" + JsonUtil.q(source) + ","
            + "\"destination\":" + JsonUtil.q(area) + ","
            + "\"route\":" + JsonUtil.stringList(res.path) + ","
            + "\"distance\":" + res.totalDistance
            + "}";
        sendJson(ex, 200, json);
    }

    private static void handleMst(HttpExchange ex) throws IOException {
        if (handleCorsPreflight(ex)) return;
        MinimumSpanningTree.MSTResult kruskal = MinimumSpanningTree.kruskal(service.getDeliveryGraph());
        MinimumSpanningTree.MSTResult prim = MinimumSpanningTree.prim(service.getDeliveryGraph(), "FoodFlow Hub");
        String json = "{"
            + "\"kruskal\":" + mstToJson(kruskal) + ","
            + "\"prim\":" + mstToJson(prim)
            + "}";
        sendJson(ex, 200, json);
    }

    private static void handleSort(HttpExchange ex) throws IOException {
        if (handleCorsPreflight(ex)) return;
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
            sendJson(ex, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }
        Map<String, String> p = parseForm(readBody(ex));
        String algo = p.getOrDefault("algorithm", "merge").toLowerCase();
        boolean asc = !"desc".equalsIgnoreCase(p.getOrDefault("order", "asc"));
        String[] parts = p.getOrDefault("data", "450,180,900,300,650,220").split(",");
        List<Integer> nums = new ArrayList<>();
        for (String s : parts) {
            if (!s.isBlank()) nums.add(Integer.parseInt(s.trim()));
        }
        int[] arr = nums.stream().mapToInt(Integer::intValue).toArray();

        SortResult res;
        switch (algo) {
            case "bubble": res = SortingAlgorithms.bubbleSort(arr, asc); break;
            case "insertion": res = SortingAlgorithms.insertionSort(arr, asc); break;
            case "quick": res = SortingAlgorithms.quickSort(arr, asc); break;
            case "radix": res = SortingAlgorithms.radixSort(arr, asc); break;
            case "shell": res = SortingAlgorithms.shellSort(arr, asc); break;
            case "bucket": res = SortingAlgorithms.bucketSort(arr, asc); break;
            case "external": res = ExternalSort.externalSort(arr, 3, asc); break;
            default: res = SortingAlgorithms.mergeSort(arr, asc); break;
        }

        String json = "{"
            + "\"algorithm\":" + JsonUtil.q(res.algorithm) + ","
            + "\"original\":" + JsonUtil.intArray(arr) + ","
            + "\"sorted\":" + JsonUtil.intArray(res.sorted) + ","
            + "\"comparisons\":" + res.comparisons + ","
            + "\"swaps\":" + res.swaps + ","
            + "\"executionTimeNs\":" + res.executionTimeNs
            + "}";
        sendJson(ex, 200, json);
    }

    private static void handleTrees(HttpExchange ex) throws IOException {
        if (handleCorsPreflight(ex)) return;
        String json = "{"
            + "\"bstHeight\":" + service.getPriceBst().height() + ","
            + "\"avlHeight\":" + service.getPriceAvl().getTreeHeight() + ","
            + "\"bstInorder\":" + JsonUtil.doubleList(service.getPriceBst().inorder()) + ","
            + "\"bstPreorder\":" + JsonUtil.doubleList(service.getPriceBst().preorder()) + ","
            + "\"bstPostorder\":" + JsonUtil.doubleList(service.getPriceBst().postorder()) + ","
            + "\"avlInorder\":" + JsonUtil.doubleList(service.getPriceAvl().inorder()) + ","
            + "\"avlRotations\":" + JsonUtil.stringList(service.getPriceAvl().getRotationLog())
            + "}";
        sendJson(ex, 200, json);
    }

    private static void handleHashTable(HttpExchange ex) throws IOException {
        if (handleCorsPreflight(ex)) return;
        List<List<String>> buckets = service.getOrderHashTable().getBucketsSnapshot();
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < buckets.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(JsonUtil.stringList(buckets.get(i)));
        }
        sb.append("]");
        String json = "{"
            + "\"capacity\":" + service.getOrderHashTable().getCapacity() + ","
            + "\"size\":" + service.getOrderHashTable().size() + ","
            + "\"collisions\":" + service.getOrderHashTable().getCollisions() + ","
            + "\"buckets\":" + sb
            + "}";
        sendJson(ex, 200, json);
    }

    private static void handleHuffman(HttpExchange ex) throws IOException {
        if (handleCorsPreflight(ex)) return;
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
            sendJson(ex, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }
        Map<String, String> p = parseForm(readBody(ex));
        String text = p.getOrDefault("text", "FOODFLOW KARACHI DELIVERY");
        HuffmanCoding.HuffmanResult res = HuffmanCoding.compressAndDecompress(text);

        StringBuilder codesJson = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<Character, String> e : res.codes.entrySet()) {
            if (!first) codesJson.append(",");
            first = false;
            codesJson.append(JsonUtil.q(String.valueOf(e.getKey()))).append(":").append(JsonUtil.q(e.getValue()));
        }
        codesJson.append("}");

        String json = "{"
            + "\"originalText\":" + JsonUtil.q(res.originalText) + ","
            + "\"encodedBits\":" + JsonUtil.q(res.encodedBits) + ","
            + "\"decodedText\":" + JsonUtil.q(res.decodedText) + ","
            + "\"originalBits\":" + res.originalBits + ","
            + "\"encodedBitLength\":" + res.encodedBitLength + ","
            + "\"compressionRatio\":" + res.compressionRatio + ","
            + "\"codes\":" + codesJson
            + "}";
        sendJson(ex, 200, json);
    }

    private static void handleAdminFood(HttpExchange ex) throws IOException {
        if (handleCorsPreflight(ex)) return;
        if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
            Map<String, String> p = parseForm(readBody(ex));
            try {
                int restId = Integer.parseInt(p.getOrDefault("restaurantId", "1"));
                double price = Double.parseDouble(p.getOrDefault("price", "300"));
                FoodItem item = service.addFoodItem(restId, p.get("name"), p.get("description"),
                    p.get("category"), price, p.get("imageUrl"));
                sendJson(ex, 200, foodToJson(item));
            } catch (Exception e) {
                sendJson(ex, 400, "{\"error\":" + JsonUtil.q(e.getMessage()) + "}");
            }
        } else if ("DELETE".equalsIgnoreCase(ex.getRequestMethod())) {
            Map<String, String> q = parseForm(ex.getRequestURI().getRawQuery());
            int id = Integer.parseInt(q.getOrDefault("id", "-1"));
            boolean removed = service.deleteFoodItem(id);
            sendJson(ex, removed ? 200 : 404, "{\"deleted\":" + removed + "}");
        } else {
            sendJson(ex, 405, "{\"error\":\"Method not allowed\"}");
        }
    }

    private static void handleStatic(HttpExchange ex) throws IOException {
        String reqPath = ex.getRequestURI().getPath();
        if ("/".equals(reqPath)) reqPath = "/index.html";
        Path target = FRONTEND_ROOT.resolve(reqPath.substring(1)).normalize();
        if (!target.startsWith(FRONTEND_ROOT) || !Files.exists(target) || Files.isDirectory(target)) {
            byte[] notFound = "Not Found".getBytes(StandardCharsets.UTF_8);
            ex.sendResponseHeaders(404, notFound.length);
            ex.getResponseBody().write(notFound);
            ex.close();
            return;
        }
        String name = target.toString().toLowerCase();
        String mime = "application/octet-stream";
        if (name.endsWith(".html")) mime = "text/html; charset=UTF-8";
        else if (name.endsWith(".css")) mime = "text/css; charset=UTF-8";
        else if (name.endsWith(".js")) mime = "application/javascript; charset=UTF-8";
        else if (name.endsWith(".png")) mime = "image/png";
        else if (name.endsWith(".jpg") || name.endsWith(".jpeg")) mime = "image/jpeg";
        else if (name.endsWith(".svg")) mime = "image/svg+xml";

        byte[] data = Files.readAllBytes(target);
        ex.getResponseHeaders().set("Content-Type", mime);
        ex.sendResponseHeaders(200, data.length);
        ex.getResponseBody().write(data);
        ex.close();
    }

    private static String foodToJson(FoodItem f) {
        return "{"
            + "\"id\":" + f.getId() + ","
            + "\"name\":" + JsonUtil.q(f.getName()) + ","
            + "\"description\":" + JsonUtil.q(f.getDescription()) + ","
            + "\"category\":" + JsonUtil.q(f.getCategory()) + ","
            + "\"price\":" + f.getPrice() + ","
            + "\"restaurantId\":" + f.getRestaurantId() + ","
            + "\"restaurantName\":" + JsonUtil.q(f.getRestaurantName()) + ","
            + "\"imageUrl\":" + JsonUtil.q(f.getImageUrl())
            + "}";
    }

    private static String orderToJson(Order o) {
        StringBuilder itemsSb = new StringBuilder("[");
        for (int i = 0; i < o.getItems().size(); i++) {
            if (i > 0) itemsSb.append(",");
            itemsSb.append(foodToJson(o.getItems().get(i)));
        }
        itemsSb.append("]");
        return "{"
            + "\"orderId\":" + JsonUtil.q(o.getOrderId()) + ","
            + "\"customer\":" + JsonUtil.q(o.getCustomerName()) + ","
            + "\"phone\":" + JsonUtil.q(o.getPhone()) + ","
            + "\"address\":" + JsonUtil.q(o.getAddress()) + ","
            + "\"area\":" + JsonUtil.q(o.getArea()) + ","
            + "\"items\":" + itemsSb + ","
            + "\"total\":" + o.getTotal() + ","
            + "\"status\":" + JsonUtil.q(o.getStatus()) + ","
            + "\"rider\":" + JsonUtil.q(o.getRiderName()) + ","
            + "\"riderPhone\":" + JsonUtil.q(o.getRiderPhone()) + ","
            + "\"route\":" + JsonUtil.stringList(o.getRoute()) + ","
            + "\"distance\":" + o.getDistance() + ","
            + "\"history\":" + JsonUtil.stringList(o.getStatusHistory())
            + "}";
    }

    private static String mstToJson(MinimumSpanningTree.MSTResult res) {
        StringBuilder edgesSb = new StringBuilder("[");
        for (int i = 0; i < res.edges.size(); i++) {
            DeliveryGraph.Edge e = res.edges.get(i);
            if (i > 0) edgesSb.append(",");
            edgesSb.append("{\"from\":").append(JsonUtil.q(e.from))
                   .append(",\"to\":").append(JsonUtil.q(e.to))
                   .append(",\"weight\":").append(e.weight).append("}");
        }
        edgesSb.append("]");
        return "{\"algorithm\":" + JsonUtil.q(res.algorithm)
            + ",\"totalWeight\":" + res.totalWeight
            + ",\"edges\":" + edgesSb + "}";
    }

    private static boolean handleCorsPreflight(HttpExchange ex) throws IOException {
        if ("OPTIONS".equalsIgnoreCase(ex.getRequestMethod())) {
            ex.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
            ex.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, DELETE, OPTIONS");
            ex.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
            ex.sendResponseHeaders(204, -1);
            ex.close();
            return true;
        }
        return false;
    }

    private static void sendJson(HttpExchange ex, int status, String json) throws IOException {
        byte[] data = json.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        ex.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        ex.sendResponseHeaders(status, data.length);
        ex.getResponseBody().write(data);
        ex.close();
    }

    private static String readBody(HttpExchange ex) throws IOException {
        return new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
    }

    private static Map<String, String> parseForm(String raw) {
        Map<String, String> map = new HashMap<>();
        if (raw == null || raw.isBlank()) return map;
        for (String pair : raw.split("&")) {
            String[] kv = pair.split("=", 2);
            String k = URLDecoder.decode(kv[0], StandardCharsets.UTF_8);
            String v = kv.length > 1 ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8) : "";
            map.put(k, v);
        }
        return map;
    }

    private static double parseDouble(String s, double def) {
        try {
            return s == null || s.isBlank() ? def : Double.parseDouble(s);
        } catch (NumberFormatException e) {
            return def;
        }
    }
}
