package com.medicine.server;

import com.medicine.model.Medicine;
import com.medicine.service.MedicineService;
import com.medicine.exception.MedicineNotFoundException;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;
import java.io.InputStream;
import java.io.OutputStream;

public class MedicineServer {

    private static final MedicineService service = new MedicineService();

    public static void startServer() throws IOException {

        int port = Integer.parseInt(
        System.getenv().getOrDefault("PORT", "8080")
);

HttpServer server = HttpServer.create(
        new InetSocketAddress(port), 0
);

        server.createContext(
                "/api/medicines",
                MedicineServer::handleMedicines
        );

        server.createContext("/", MedicineServer::handleFrontend);

        server.setExecutor(null);
        server.start();

        System.out.println("Medicine Server started on port: " + port);
        System.out.println("Open: http://localhost:8080");
    }

    
// Serve frontend files from JAR classpath
private static void handleFrontend(HttpExchange exchange)
        throws IOException {

    String path = exchange.getRequestURI().getPath();

    if (path.equals("/")) {
        path = "/index.html";
    }

    // Prevent directory traversal
    if (path.contains("..")) {
        sendText(exchange, 400, "Invalid file path");
        return;
    }

    String resourcePath = "/static" + path;

    try (InputStream input = MedicineServer.class
            .getResourceAsStream(resourcePath)) {

        if (input == null) {
            sendText(exchange, 404, "File not found");
            return;
        }

        byte[] content = input.readAllBytes();

        String contentType = "application/octet-stream";

        if (path.endsWith(".html")) {
            contentType = "text/html; charset=UTF-8";
        } else if (path.endsWith(".css")) {
            contentType = "text/css; charset=UTF-8";
        } else if (path.endsWith(".js")) {
            contentType = "application/javascript; charset=UTF-8";
        }

        exchange.getResponseHeaders().set(
                "Content-Type", contentType
        );

        if ("HEAD".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(200, -1);
            exchange.close();
            return;
        }

        exchange.sendResponseHeaders(200, content.length);

        try (OutputStream out = exchange.getResponseBody()) {
            out.write(content);
        }
    }
}
        


    // Handle medicine API requests
    private static void handleMedicines(HttpExchange exchange)
            throws IOException {

        try {

            String path = exchange.getRequestURI().getPath();
            String method = exchange.getRequestMethod();

            String base = "/api/medicines";
            String remaining = path.substring(base.length());

            if (remaining.isEmpty() || remaining.equals("/")) {

                if (method.equals("GET")) {

                    String query =
                            exchange.getRequestURI().getRawQuery();

                    if (query != null && query.startsWith("search=")) {

                        String value = URLDecoder.decode(
                                query.substring(7),
                                StandardCharsets.UTF_8
                        );

                        searchMedicines(exchange, value);

                    } else {
                        getMedicines(exchange);
                    }

                } else if (method.equals("POST")) {

                    addMedicine(exchange);

                } else {

                    sendText(exchange, 405, "Method not supported");
                }

            } else {

                String idText = remaining.substring(1);

                if (idText.contains("/") || idText.isBlank()) {
                    sendText(exchange, 400, "Invalid medicine ID");
                    return;
                }

                int id = Integer.parseInt(idText);

                if (id <= 0) {
                    sendText(exchange, 400, "Invalid medicine ID");
                    return;
                }

                if (method.equals("PUT")) {

                    updateMedicine(exchange, id);

                } else if (method.equals("DELETE")) {

                    deleteMedicine(exchange, id);

                } else {

                    sendText(exchange, 405, "Method not supported");
                }
            }

        } catch (NumberFormatException e) {

            sendText(exchange, 400, "Invalid ID or number format");

        } catch (IllegalArgumentException e) {

            sendText(exchange, 400, e.getMessage());

        } catch (MedicineNotFoundException e) {

            sendText(exchange, 404, e.getMessage());

        } catch (java.time.format.DateTimeParseException e) {

            sendText(exchange, 400,
                    "Enter a valid expiry date in YYYY-MM-DD format.");

        } catch (SQLException e) {

            e.printStackTrace();

            sendText(exchange, 500,
                    "Database error. Check MySQL connection.");

        } catch (Exception e) {

            e.printStackTrace();

            sendText(exchange, 500, "Internal server error");
        }
    }
    

    // Get all medicines
    private static void getMedicines(HttpExchange exchange)
            throws SQLException, IOException {

        List<Medicine> medicines = service.getAllMedicines();

        sendJson(exchange, 200, medicinesToJson(medicines));
    }

    // Search medicine by ID or name
    private static void searchMedicines(
            HttpExchange exchange, String value)
            throws SQLException, IOException {

        if (value.isBlank()) {
            sendText(exchange, 400, "Enter a medicine ID or name");
            return;
        }

        List<Medicine> results;

        if (value.matches("\\d+")) {

            Medicine medicine = service.searchMedicine(
                    Integer.parseInt(value)
            );

            results = new ArrayList<>();

            if (medicine != null) {
                results.add(medicine);
            }

        } else {

            results = service.searchMedicine(value);
        }

        sendJson(exchange, 200, medicinesToJson(results));
    }

    // Add new medicine
    private static void addMedicine(HttpExchange exchange)
            throws IOException, SQLException {

        Map<String, String> data = readForm(exchange);

        String name = required(data, "medicineName");
        String category = required(data, "category");

        int quantity = Integer.parseInt(
                required(data, "quantity")
        );

        double price = Double.parseDouble(
                required(data, "price")
        );

        String expiryDate = required(data, "expiryDate");

        validateMedicine(
                name, category, quantity, price, expiryDate
        );

        Medicine medicine = new Medicine(
                0,
                name,
                category,
                quantity,
                price,
                expiryDate
        );

        if (service.addMedicine(medicine)) {

            sendText(exchange, 201, "Medicine added successfully!");

        } else {

            sendText(exchange, 500, "Unable to add medicine");
        }
    }

    // Update medicine stock
    private static void updateMedicine(
            HttpExchange exchange, int id)
            throws IOException, SQLException {

        Map<String, String> data = readForm(exchange);

        int quantity = Integer.parseInt(
                required(data, "quantity")
        );

        if (quantity < 0) {
            throw new IllegalArgumentException(
                    "Quantity cannot be negative"
            );
        }

        if (service.updateStock(id, quantity)) {

            sendText(exchange, 200, "Stock updated successfully!");

        } else {

            throw new MedicineNotFoundException(
                    "Medicine with ID " + id + " was not found."
            );
        }
    }

    // Delete medicine
    private static void deleteMedicine(
            HttpExchange exchange, int id)
            throws IOException, SQLException {

        if (service.deleteMedicine(id)) {

            sendText(exchange, 200, "Medicine deleted successfully!");

        } else {

            throw new MedicineNotFoundException(
                    "Medicine with ID " + id + " was not found."
            );
        }
    }

    // Validate medicine details
    private static void validateMedicine(
            String name,
            String category,
            int quantity,
            double price,
            String expiryDate) {

        if (name.isBlank() || category.isBlank()) {
            throw new IllegalArgumentException(
                    "Name and category are required."
            );
        }

        if (name.length() > 100 || category.length() > 50) {
            throw new IllegalArgumentException(
                    "Name or category is too long."
            );
        }

        if (quantity < 0 || price < 0 || !Double.isFinite(price)) {
            throw new IllegalArgumentException(
                    "Enter valid non-negative quantity and price."
            );
        }

        LocalDate.parse(expiryDate);
    }

    // Read form data
    private static Map<String, String> readForm(HttpExchange exchange)
            throws IOException {

        String body = new String(
                exchange.getRequestBody().readAllBytes(),
                StandardCharsets.UTF_8
        );

        Map<String, String> data = new HashMap<>();

        for (String pair : body.split("&")) {

            String[] parts = pair.split("=", 2);

            if (parts.length == 2) {

                data.put(
                        URLDecoder.decode(
                                parts[0], StandardCharsets.UTF_8
                        ),
                        URLDecoder.decode(
                                parts[1], StandardCharsets.UTF_8
                        )
                );
            }
        }

        return data;
    }

    // Check required form fields
    private static String required(
            Map<String, String> data, String key) {

        String value = data.get(key);

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "Missing required field: " + key
            );
        }

        return value.trim();
    }

    // Convert medicine list into JSON
    private static String medicinesToJson(
            List<Medicine> medicines) {

        StringBuilder json = new StringBuilder("[");

        for (int i = 0; i < medicines.size(); i++) {

            Medicine m = medicines.get(i);

            json.append("{")
                    .append("\"medicineId\":")
                    .append(m.getMedicineId()).append(",")

                    .append("\"medicineName\":\"")
                    .append(escapeJson(m.getMedicineName())).append("\",")

                    .append("\"category\":\"")
                    .append(escapeJson(m.getCategory())).append("\",")

                    .append("\"quantity\":")
                    .append(m.getQuantity()).append(",")

                    .append("\"price\":")
                    .append(m.getPrice()).append(",")

                    .append("\"expiryDate\":\"")
                    .append(escapeJson(m.getExpiryDate()))
                    .append("\"")

                    .append("}");

            if (i < medicines.size() - 1) {
                json.append(",");
            }
        }

        return json.append("]").toString();
    }

    // Escape special JSON characters
    private static String escapeJson(String value) {

        if (value == null) {
            return "";
        }

        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"");
    }

    // Send JSON response
    private static void sendJson(
            HttpExchange exchange,
            int status,
            String json) throws IOException {

        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type",
                "application/json; charset=UTF-8"
        );

        exchange.sendResponseHeaders(status, bytes.length);

        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }

    // Send text response
    private static void sendText(
            HttpExchange exchange,
            int status,
            String message) throws IOException {

        byte[] bytes = message.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type",
                "text/plain; charset=UTF-8"
        );

        exchange.sendResponseHeaders(status, bytes.length);

        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }
}
