import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.awt.Desktop;
import java.io.*;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;

/**
 * Main.java
 * ShopWise AI - Personal AI-Powered Online Shopping Cart Application
 * Demonstrates:
 * 1. ENCAPSULATION (User, Product, CartItem, ShoppingCart, Address, Recommendation)
 * 2. INHERITANCE (Payment -> UPIPayment, CardPayment, CashOnDelivery)
 * 3. POLYMORPHISM (Dynamic dispatch of Payment methods during checkout)
 * 4. ABSTRACTION (Abstract Payment class defining contracts for payment processing)
 *
 * Provides:
 * - Built-in zero-dependency HTTP server serving the modern Web UI and REST API
 * - Interactive Terminal Console Menu for college project demonstrations
 */
public class Main {

    private static Scanner sc = new Scanner(System.in);
    private static List<Product> catalog = buildCatalog();
    private static ShoppingCart cart = new ShoppingCart();
    private static ShoppingAssistant assistant = new ShoppingAssistant();
    private static List<Order> orderHistory = new ArrayList<>();
    private static HttpServer server;
    private static int serverPort = 8080;

    public static final String[] CATEGORIES = {
        "Electronics", "Gadgets", "Fashion", "Home", "Kitchen", "Essentials"
    };

    public static void main(String[] args) {
        // 1. Start the embedded web server in background
        startWebServer();

        // 2. Display Welcome Banner & Terminal Menu
        showWelcomeBanner();

        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = readInt("Enter your choice: ");

            switch (choice) {
                case 1:
                    browseByCategory();
                    break;
                case 2:
                    viewAllProducts();
                    break;
                case 3:
                    runShoppingAssistant();
                    break;
                case 4:
                    viewCart();
                    break;
                case 5:
                    checkout();
                    break;
                case 6:
                    openWebInterfaceInBrowser();
                    break;
                case 7:
                    viewOrderHistory();
                    break;
                case 0:
                    running = false;
                    System.out.println("\nThank you for choosing ShopWise AI! Have a wonderful day.");
                    stopWebServer();
                    break;
                default:
                    System.out.println("Invalid choice. Please select an option between 0 and 7.");
            }
        }
        sc.close();
        System.exit(0);
    }

    // =========================================================================
    // 1. HOME PAGE & CLI PRESENTATION
    // =========================================================================

    private static void showWelcomeBanner() {
        System.out.println("\n========================================================================");
        System.out.println("      🛍️  WELCOME TO SHOPWISE AI - SMART ONLINE SHOPPING SYSTEM  🛍️     ");
        System.out.println("     Empowering your shopping journey with AI recommendations & OOP    ");
        System.out.println("========================================================================");
        System.out.println("Available Categories: " + String.join(" | ", CATEGORIES));
        System.out.println("🌐 Web Application running live at: http://localhost:" + serverPort);
        System.out.println("========================================================================\n");
    }

    private static void printMainMenu() {
        System.out.println("\n----------------- MAIN MENU -----------------");
        System.out.println("1. Browse Products by Category");
        System.out.println("2. View All Products");
        System.out.println("3. 🤖 Personal Shopping Assistant (AI Match)");
        System.out.println("4. 🛒 View Shopping Cart (" + cart.getItemCount() + " item(s))");
        System.out.println("5. 💳 Checkout & Payment");
        System.out.println("6. 🌐 Open Modern Web UI in Browser");
        System.out.println("7. 📋 View Order History");
        System.out.println("0. Exit");
        System.out.println("---------------------------------------------");
    }

    // =========================================================================
    // 2. PRODUCT DISPLAY & BROWSING
    // =========================================================================

    private static void browseByCategory() {
        System.out.println("\nSelect a Category to Browse:");
        for (int i = 0; i < CATEGORIES.length; i++) {
            System.out.printf("%d. %s%n", (i + 1), CATEGORIES[i]);
        }
        int c = readInt("Choose category (1-" + CATEGORIES.length + ", 0 to cancel): ");
        if (c == 0) return;
        if (c < 1 || c > CATEGORIES.length) {
            System.out.println("Invalid category selection.");
            return;
        }

        String chosenCat = CATEGORIES[c - 1];
        List<Product> filtered = new ArrayList<>();
        for (Product p : catalog) {
            if (p.getCategory().equalsIgnoreCase(chosenCat)) {
                filtered.add(p);
            }
        }
        System.out.println("\n=== " + chosenCat.toUpperCase() + " CATALOG ===");
        showProductListAndActions(filtered);
    }

    private static void viewAllProducts() {
        System.out.println("\n=== ALL PRODUCTS CATALOG ===");
        showProductListAndActions(catalog);
    }

    private static void showProductListAndActions(List<Product> products) {
        if (products.isEmpty()) {
            System.out.println("No products available in this category.");
            return;
        }
        for (Product p : products) {
            System.out.println(p.getShortInfo());
        }
        System.out.println("\nActions: 1. View Details | 2. Add to Cart | 0. Back");
        int action = readInt("Select action: ");
        if (action == 0) return;

        int id = readInt("Enter Product ID: ");
        Product p = findProductById(id);
        if (p == null) {
            System.out.println("Product not found with ID: " + id);
            return;
        }

        if (action == 1) {
            System.out.println("\n" + p.getDetails());
            System.out.print("\nWould you like to add this product to your cart? (y/n): ");
            String ans = sc.nextLine().trim().toLowerCase();
            if (ans.equals("y") || ans.equals("yes")) {
                int qty = readInt("Enter quantity: ");
                System.out.println(cart.addProduct(p, qty));
            }
        } else if (action == 2) {
            int qty = readInt("Enter quantity: ");
            System.out.println(cart.addProduct(p, qty));
        } else {
            System.out.println("Invalid action.");
        }
    }

    // =========================================================================
    // 3, 4, 5, 6. PERSONAL SHOPPING ASSISTANT & AI MATCH SCORING
    // =========================================================================

    private static void runShoppingAssistant() {
        System.out.println("\n=========================================================");
        System.out.println("       🤖 PERSONAL SHOPPING ASSISTANT - SHOPWISE AI      ");
        System.out.println("=========================================================");
        System.out.println("Tell us your budget, category, purpose, and preferences.");
        System.out.println("Our AI engine will calculate match scores and find the best deals!\n");

        double budget = readDouble("Enter your budget in ₹ (e.g., 5000, or 0 for any): ");

        System.out.println("Available Categories: " + String.join(", ", CATEGORIES) + " (or press Enter for any)");
        System.out.print("Preferred category: ");
        String category = sc.nextLine().trim();

        System.out.print("Purpose (e.g. study, gym, office, travel, daily wear, cooking): ");
        String purpose = sc.nextLine().trim();

        System.out.print("Preferences (e.g. lightweight, durable, budget, premium, wireless, compact): ");
        String preference = sc.nextLine().trim();

        System.out.println("\n⏳ Analyzing product catalog with ShopWise AI scoring rules...");
        List<Recommendation> recs = assistant.recommend(catalog, budget, category, purpose, preference);

        if (recs.isEmpty()) {
            System.out.println("No products matched your criteria.");
            return;
        }

        System.out.println("\n🎯 TOP AI RECOMMENDATIONS FOR YOU:");
        int count = Math.min(5, recs.size());
        for (int i = 0; i < count; i++) {
            recs.get(i).print();
        }

        System.out.println("\n1. Add a recommended product to cart");
        System.out.println("0. Return to main menu");
        int act = readInt("Choose action: ");
        if (act == 1) {
            int pid = readInt("Enter Product ID to add: ");
            Product p = findProductById(pid);
            if (p != null) {
                int qty = readInt("Enter quantity: ");
                System.out.println(cart.addProduct(p, qty));
            } else {
                System.out.println("Product not found.");
            }
        }
    }

    // =========================================================================
    // 7. SHOPPING CART MANAGEMENT
    // =========================================================================

    private static void viewCart() {
        if (cart.isEmpty()) {
            System.out.println("\n🛒 Your shopping cart is empty. Start shopping to add items!");
            return;
        }

        System.out.println("\n====================== YOUR CART ======================");
        for (CartItem item : cart.getItems()) {
            System.out.printf("[%d] %-26s x %-2d = ₹%-9.2f (Stock: %d)%n",
                    item.getProduct().getId(),
                    item.getProduct().getName(),
                    item.getQuantity(),
                    item.getItemTotal(),
                    item.getProduct().getStock());
        }
        System.out.println("-------------------------------------------------------");
        System.out.printf("Subtotal     : ₹%.2f%n", cart.getSubtotal());
        System.out.printf("Delivery Fee : ₹%.2f %s%n", cart.getDeliveryFee(),
                cart.getDeliveryFee() == 0 ? "(FREE Delivery for orders > ₹1000!)" : "");
        System.out.printf("Total Payable: ₹%.2f%n", cart.getTotal());
        System.out.println("-------------------------------------------------------");

        System.out.println("Actions: 1. Increase Qty | 2. Decrease Qty | 3. Remove Item | 4. Proceed to Checkout | 0. Back");
        int act = readInt("Choose action: ");
        switch (act) {
            case 1: {
                int id = readInt("Enter Product ID: ");
                System.out.println(cart.increaseQuantity(id));
                break;
            }
            case 2: {
                int id = readInt("Enter Product ID: ");
                System.out.println(cart.decreaseQuantity(id));
                break;
            }
            case 3: {
                int id = readInt("Enter Product ID: ");
                System.out.println(cart.removeProduct(id));
                break;
            }
            case 4:
                checkout();
                break;
            case 0:
                break;
            default:
                System.out.println("Invalid option.");
        }
    }

    // =========================================================================
    // 8, 9, 10, 11. CART VALIDATION, ADDRESS, PAYMENT & ORDER CONFIRMATION
    // =========================================================================

    private static void checkout() {
        if (cart.isEmpty()) {
            System.out.println("\nYour cart is empty. Please add items before checking out.");
            return;
        }

        // 8. Cart Validation
        List<String> validationErrors = cart.validateForCheckout();
        if (!validationErrors.isEmpty()) {
            System.out.println("\n⚠️ Cannot proceed to checkout due to the following stock issues:");
            for (String err : validationErrors) {
                System.out.println("   ❌ " + err);
            }
            return;
        }

        // 9. Delivery and Billing Address
        System.out.println("\n=======================================================");
        System.out.println("             DELIVERY & BILLING ADDRESS                ");
        System.out.println("=======================================================");
        System.out.print("Full Name   : ");
        String name = sc.nextLine().trim();
        System.out.print("Door Number : ");
        String door = sc.nextLine().trim();
        System.out.print("Street      : ");
        String street = sc.nextLine().trim();
        System.out.print("City        : ");
        String city = sc.nextLine().trim();
        System.out.print("State       : ");
        String state = sc.nextLine().trim();
        System.out.print("Pincode     : ");
        String pincode = sc.nextLine().trim();
        System.out.print("Phone       : ");
        String phone = sc.nextLine().trim();

        Address address = new Address(name, door, street, city, state, pincode, phone);
        if (!address.isValid()) {
            System.out.println("Please provide all required address fields, a 6-digit pincode, and a valid 10-digit mobile number.");
            return;
        }

        double totalPayable = cart.getTotal();
        System.out.printf("%nTotal Payable Amount: ₹%.2f%n", totalPayable);

        // 10. Payment Options (Polymorphic hierarchy)
        System.out.println("\n--- SELECT PAYMENT METHOD ---");
        System.out.println("1. UPI (GPay, PhonePe, Paytm, BHIM)");
        System.out.println("2. Debit / Credit Card");
        System.out.println("3. Cash on Delivery (COD)");
        System.out.println("0. Cancel Checkout");

        int pChoice = readInt("Choose payment option (1-3): ");
        Payment payment = null;

        switch (pChoice) {
            case 1:
                System.out.print("Enter your UPI ID (e.g. user@okhdfcbank / mobile@upi): ");
                String upi = sc.nextLine().trim();
                payment = new UPIPayment(totalPayable, upi);
                break;
            case 2:
                System.out.print("Enter 16-Digit Card Number: ");
                String cNum = sc.nextLine().trim();
                System.out.print("Card Holder Name: ");
                String cHolder = sc.nextLine().trim();
                System.out.print("Expiry (MM/YY): ");
                String cExp = sc.nextLine().trim();
                System.out.print("CVV (3 digits): ");
                String cCvv = sc.nextLine().trim();
                payment = new CardPayment(totalPayable, cNum, cHolder, cExp, cCvv);
                break;
            case 3:
                payment = new CashOnDelivery(totalPayable);
                break;
            case 0:
                System.out.println("Checkout cancelled.");
                return;
            default:
                System.out.println("Invalid payment option.");
                return;
        }

        // 10. Polymorphic Payment Processing
        System.out.println("\n💳 Processing payment via " + payment.getPaymentMethodName() + "...");
        boolean paymentSuccess = payment.processPayment();

        if (!paymentSuccess) {
            System.out.println("❌ Payment Failed! Please check your payment credentials and try again.");
            return;
        }

        // Reduce stock in catalog
        for (CartItem item : cart.getItems()) {
            item.getProduct().reduceStock(item.getQuantity());
        }

        // 11. Create and display Order Confirmation
        Order order = new Order(cart.getItems(), address, payment, totalPayable);
        orderHistory.add(order);
        order.printConfirmation();

        // Clear cart after successful checkout
        cart.clear();
    }

    private static void viewOrderHistory() {
        if (orderHistory.isEmpty()) {
            System.out.println("\nNo orders placed yet. Add products to cart and checkout to create your first order!");
            return;
        }
        System.out.println("\n=== ORDER HISTORY (" + orderHistory.size() + " orders) ===");
        for (Order o : orderHistory) {
            System.out.printf("Order ID: %s | Date: %s | Total: ₹%.2f | Status: %s | Items: %d%n",
                    o.getOrderId(), o.getOrderDate(), o.getTotalAmount(), o.getOrderStatus(), o.getItems().size());
        }
    }

    private static void openWebInterfaceInBrowser() {
        String url = "http://localhost:" + serverPort;
        System.out.println("\nOpening Web Interface at: " + url);
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(new URI(url));
            } else {
                new ProcessBuilder("rundll32", "url.dll,FileProtocolHandler", url).start();
            }
        } catch (Exception e) {
            System.out.println("Could not automatically open browser. Please open: " + url + " manually.");
        }
    }

    // =========================================================================
    // EMBEDDED HTTP SERVER (ZERO DEPENDENCY - PURE JAVA STANDARD LIBRARY)
    // =========================================================================

    private static void startWebServer() {
        try {
            server = HttpServer.create(new InetSocketAddress(serverPort), 0);

            // Static file handlers
            server.createContext("/", new StaticFileHandler("index.html", "text/html; charset=UTF-8"));
            server.createContext("/style.css", new StaticFileHandler("style.css", "text/css; charset=UTF-8"));
            server.createContext("/app.js", new StaticFileHandler("app.js", "application/javascript; charset=UTF-8"));

            // REST API endpoints
            server.createContext("/api/products", new ProductsApiHandler());
            server.createContext("/api/recommend", new RecommendApiHandler());
            server.createContext("/api/cart", new CartApiHandler());
            server.createContext("/api/checkout", new CheckoutApiHandler());
            server.createContext("/api/orders", new OrdersApiHandler());

            server.setExecutor(null); // default executor
            server.start();
        } catch (IOException e) {
            // If port 8080 is taken, attempt on 8081
            try {
                serverPort = 8081;
                server = HttpServer.create(new InetSocketAddress(serverPort), 0);
                server.createContext("/", new StaticFileHandler("index.html", "text/html; charset=UTF-8"));
                server.createContext("/style.css", new StaticFileHandler("style.css", "text/css; charset=UTF-8"));
                server.createContext("/app.js", new StaticFileHandler("app.js", "application/javascript; charset=UTF-8"));
                server.createContext("/api/products", new ProductsApiHandler());
                server.createContext("/api/recommend", new RecommendApiHandler());
                server.createContext("/api/cart", new CartApiHandler());
                server.createContext("/api/checkout", new CheckoutApiHandler());
                server.createContext("/api/orders", new OrdersApiHandler());
                server.setExecutor(null);
                server.start();
            } catch (Exception ex) {
                System.err.println("Could not start embedded web server: " + ex.getMessage());
            }
        }
    }

    private static void stopWebServer() {
        if (server != null) {
            server.stop(0);
        }
    }

    // --- HTTP Handlers ---

    static class StaticFileHandler implements HttpHandler {
        private String fileName;
        private String contentType;

        public StaticFileHandler(String fileName, String contentType) {
            this.fileName = fileName;
            this.contentType = contentType;
        }

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            File file = new File(fileName);
            if (!file.exists()) {
                String notFound = "File not found: " + fileName;
                exchange.sendResponseHeaders(404, notFound.length());
                OutputStream os = exchange.getResponseBody();
                os.write(notFound.getBytes());
                os.close();
                return;
            }
            byte[] bytes = Files.readAllBytes(file.toPath());
            exchange.getResponseHeaders().set("Content-Type", contentType);
            exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
            exchange.sendResponseHeaders(200, bytes.length);
            OutputStream os = exchange.getResponseBody();
            os.write(bytes);
            os.close();
        }
    }

    static class ProductsApiHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            addCorsHeaders(exchange);
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < catalog.size(); i++) {
                sb.append(productToJson(catalog.get(i)));
                if (i < catalog.size() - 1) sb.append(",");
            }
            sb.append("]");

            sendJsonResponse(exchange, 200, sb.toString());
        }
    }

    static class RecommendApiHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            addCorsHeaders(exchange);
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            String query = exchange.getRequestURI().getQuery();
            Map<String, String> params = parseQuery(query);

            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                String body = readBody(exchange);
                params.putAll(parseJsonParams(body));
            }

            double budget = 0.0;
            try {
                if (params.containsKey("budget")) {
                    budget = Double.parseDouble(params.get("budget"));
                }
            } catch (Exception ignored) {}

            String category = params.getOrDefault("category", "");
            String purpose = params.getOrDefault("purpose", "");
            String preference = params.getOrDefault("preference", "");

            List<Recommendation> recs = assistant.recommend(catalog, budget, category, purpose, preference);

            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < recs.size(); i++) {
                Recommendation r = recs.get(i);
                sb.append("{")
                  .append("\"matchScore\":").append(r.getMatchScore()).append(",")
                  .append("\"decision\":").append(jsonEscape(r.getDecision())).append(",")
                  .append("\"reason\":").append(jsonEscape(r.getReason())).append(",")
                  .append("\"savings\":").append(r.getSavings()).append(",")
                  .append("\"product\":").append(productToJson(r.getProduct()));

                if (r.hasAlternative()) {
                    sb.append(",\"alternativeProduct\":").append(productToJson(r.getAlternativeProduct()));
                }
                sb.append("}");
                if (i < recs.size() - 1) sb.append(",");
            }
            sb.append("]");

            sendJsonResponse(exchange, 200, sb.toString());
        }
    }

    static class CartApiHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            addCorsHeaders(exchange);
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            String method = exchange.getRequestMethod();
            if ("POST".equalsIgnoreCase(method)) {
                String body = readBody(exchange);
                Map<String, String> data = parseJsonParams(body);
                String action = data.getOrDefault("action", "add");
                int productId = parseInt(data.get("productId"), -1);
                int quantity = parseInt(data.get("quantity"), 1);

                String message = "";
                boolean success = true;

                if ("add".equalsIgnoreCase(action)) {
                    Product p = findProductById(productId);
                    if (p != null) {
                        message = cart.addProduct(p, quantity);
                        success = !message.startsWith("Cannot")
                                && !message.startsWith("Sorry")
                                && !message.startsWith("Invalid")
                                && !message.startsWith("Please");
                    } else {
                        message = "Product not found.";
                        success = false;
                    }
                } else if ("increase".equalsIgnoreCase(action)) {
                    message = cart.increaseQuantity(productId);
                    success = !message.startsWith("Cannot") && !message.startsWith("Item not found");
                } else if ("decrease".equalsIgnoreCase(action)) {
                    message = cart.decreaseQuantity(productId);
                    success = !message.startsWith("Item not found");
                } else if ("remove".equalsIgnoreCase(action)) {
                    message = cart.removeProduct(productId);
                    success = !message.equals("Product was not found in cart.");
                } else if ("clear".equalsIgnoreCase(action)) {
                    cart.clear();
                    message = "Cart cleared.";
                } else {
                    message = "Unknown cart action.";
                    success = false;
                }

                String json = String.format("{\"success\":%b,\"message\":%s,\"cart\":%s}",
                        success, jsonEscape(message), cartToJson(cart));
                sendJsonResponse(exchange, 200, json);
                return;
            }

            // GET request: return current cart state
            sendJsonResponse(exchange, 200, cartToJson(cart));
        }
    }

    static class CheckoutApiHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            addCorsHeaders(exchange);
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendJsonResponse(exchange, 405, "{\"success\":false,\"message\":\"Method not allowed\"}");
                return;
            }

            String body = readBody(exchange);
            Map<String, String> data = parseJsonParams(body);

            // Validate cart
            List<String> errors = cart.validateForCheckout();
            if (!errors.isEmpty()) {
                String errStr = String.join(", ", errors);
                sendJsonResponse(exchange, 400, String.format("{\"success\":false,\"message\":%s}", jsonEscape(errStr)));
                return;
            }

            // Extract address
            String fullName = data.getOrDefault("fullName", "");
            String door = data.getOrDefault("doorNumber", "");
            String street = data.getOrDefault("street", "");
            String city = data.getOrDefault("city", "");
            String state = data.getOrDefault("state", "");
            String pincode = data.getOrDefault("pincode", "");
            String phone = data.getOrDefault("phone", "");

            Address address = new Address(fullName, door, street, city, state, pincode, phone);
            if (!address.isValid()) {
                sendJsonResponse(exchange, 400,
                        "{\"success\":false,\"message\":\"Enter all address fields, a 6-digit pincode, and a valid 10-digit mobile number.\"}");
                return;
            }

            // Extract payment
            String paymentType = data.getOrDefault("paymentType", "").toUpperCase();
            double total = cart.getTotal();
            Payment payment;

            if ("CARD".equals(paymentType)) {
                payment = new CardPayment(total, "4111111111111111", "ShopWise Demo", "12/30", "123");
            } else if ("COD".equals(paymentType) || "CASH".equals(paymentType)) {
                payment = new CashOnDelivery(total);
            } else if ("UPI".equals(paymentType)) {
                String upiId = data.getOrDefault("upiId", "customer@upi");
                payment = new UPIPayment(total, upiId);
            } else {
                sendJsonResponse(exchange, 400,
                        "{\"success\":false,\"message\":\"Choose Card, Cash on Delivery, or UPI.\"}");
                return;
            }

            boolean payOk = payment.processPayment();
            if (!payOk) {
                sendJsonResponse(exchange, 400, "{\"success\":false,\"message\":\"Payment validation failed. Please check payment details.\"}");
                return;
            }

            // Deduct stock
            for (CartItem item : cart.getItems()) {
                item.getProduct().reduceStock(item.getQuantity());
            }

            // Create order
            Order order = new Order(cart.getItems(), address, payment, total);
            orderHistory.add(order);

            // Log to console
            order.printConfirmation();

            // Clear cart
            cart.clear();

            // Return JSON confirmation
            StringBuilder sb = new StringBuilder("{");
            sb.append("\"success\":true,");
            sb.append("\"orderId\":").append(jsonEscape(order.getOrderId())).append(",");
            sb.append("\"orderDate\":").append(jsonEscape(order.getOrderDate())).append(",");
            sb.append("\"orderStatus\":").append(jsonEscape(order.getOrderStatus())).append(",");
            sb.append("\"totalAmount\":").append(order.getTotalAmount()).append(",");
            sb.append("\"paymentMethod\":").append(jsonEscape(payment.getPaymentMethodName())).append(",");
            sb.append("\"paymentSummary\":").append(jsonEscape(payment.getPaymentSummary())).append(",");
            sb.append("\"deliveryAddress\":").append(jsonEscape(address.getSingleLine())).append(",");
            sb.append("\"items\":[");
            List<CartItem> orderItems = order.getItems();
            for (int i = 0; i < orderItems.size(); i++) {
                CartItem item = orderItems.get(i);
                sb.append("{")
                  .append("\"productId\":").append(item.getProduct().getId()).append(",")
                  .append("\"name\":").append(jsonEscape(item.getProduct().getName())).append(",")
                  .append("\"price\":").append(item.getProduct().getPrice()).append(",")
                  .append("\"quantity\":").append(item.getQuantity()).append(",")
                  .append("\"itemTotal\":").append(item.getItemTotal())
                  .append("}");
                if (i < orderItems.size() - 1) sb.append(",");
            }
            sb.append("],\"cart\":").append(cartToJson(cart)).append("}");

            sendJsonResponse(exchange, 200, sb.toString());
        }
    }

    static class OrdersApiHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            addCorsHeaders(exchange);
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < orderHistory.size(); i++) {
                Order o = orderHistory.get(i);
                sb.append("{")
                  .append("\"orderId\":").append(jsonEscape(o.getOrderId())).append(",")
                  .append("\"orderDate\":").append(jsonEscape(o.getOrderDate())).append(",")
                  .append("\"totalAmount\":").append(o.getTotalAmount()).append(",")
                  .append("\"status\":").append(jsonEscape(o.getOrderStatus())).append(",")
                  .append("\"payment\":").append(jsonEscape(o.getPayment() != null ? o.getPayment().getPaymentMethodName() : ""))
                  .append("}");
                if (i < orderHistory.size() - 1) sb.append(",");
            }
            sb.append("]");

            sendJsonResponse(exchange, 200, sb.toString());
        }
    }

    // =========================================================================
    // JSON & HTTP UTILITY HELPERS (ZERO EXTERNAL DEPENDENCY)
    // =========================================================================

    private static String productToJson(Product p) {
        return String.format(Locale.US,
                "{\"id\":%d,\"name\":%s,\"category\":%s,\"price\":%.2f,\"stock\":%d," +
                "\"purposeTags\":%s,\"preferenceTags\":%s,\"description\":%s,\"rating\":%.1f,\"imageUrl\":%s}",
                p.getId(),
                jsonEscape(p.getName()),
                jsonEscape(p.getCategory()),
                p.getPrice(),
                p.getStock(),
                jsonEscape(p.getPurposeTags()),
                jsonEscape(p.getPreferenceTags()),
                jsonEscape(p.getDescription()),
                p.getRating(),
                jsonEscape(p.getImageUrl() != null ? p.getImageUrl() : ""));
    }

    private static String cartToJson(ShoppingCart cart) {
        StringBuilder sb = new StringBuilder("{");
        sb.append("\"subtotal\":").append(String.format(Locale.US, "%.2f", cart.getSubtotal())).append(",");
        sb.append("\"deliveryFee\":").append(String.format(Locale.US, "%.2f", cart.getDeliveryFee())).append(",");
        sb.append("\"total\":").append(String.format(Locale.US, "%.2f", cart.getTotal())).append(",");
        sb.append("\"itemCount\":").append(cart.getItemCount()).append(",");
        sb.append("\"items\":[");
        List<CartItem> items = cart.getItems();
        for (int i = 0; i < items.size(); i++) {
            CartItem it = items.get(i);
            sb.append("{")
              .append("\"product\":").append(productToJson(it.getProduct())).append(",")
              .append("\"quantity\":").append(it.getQuantity()).append(",")
              .append("\"itemTotal\":").append(String.format(Locale.US, "%.2f", it.getItemTotal()))
              .append("}");
            if (i < items.size() - 1) sb.append(",");
        }
        sb.append("]}");
        return sb.toString();
    }

    private static String jsonEscape(String s) {
        if (s == null) return "\"\"";
        StringBuilder sb = new StringBuilder("\"");
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\b': sb.append("\\b"); break;
                case '\f': sb.append("\\f"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < ' ') {
                        String hex = "000" + Integer.toHexString(c);
                        sb.append("\\u").append(hex.substring(hex.length() - 4));
                    } else {
                        sb.append(c);
                    }
            }
        }
        sb.append("\"");
        return sb.toString();
    }

    private static void addCorsHeaders(HttpExchange exchange) {
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type, Authorization");
    }

    private static void sendJsonResponse(HttpExchange exchange, int statusCode, String response) throws IOException {
        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        OutputStream os = exchange.getResponseBody();
        os.write(bytes);
        os.close();
    }

    private static String readBody(HttpExchange exchange) throws IOException {
        InputStream is = exchange.getRequestBody();
        BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }
        return sb.toString();
    }

    private static Map<String, String> parseQuery(String query) {
        Map<String, String> map = new HashMap<>();
        if (query == null || query.isEmpty()) return map;
        String[] pairs = query.split("&");
        for (String pair : pairs) {
            String[] kv = pair.split("=", 2);
            if (kv.length == 2) {
                try {
                    map.put(URLDecoder.decode(kv[0], "UTF-8"), URLDecoder.decode(kv[1], "UTF-8"));
                } catch (Exception ignored) {}
            }
        }
        return map;
    }

    private static Map<String, String> parseJsonParams(String json) {
        Map<String, String> map = new HashMap<>();
        if (json == null || json.trim().isEmpty()) return map;
        String trimmed = json.trim();
        if (trimmed.startsWith("{") && trimmed.endsWith("}")) {
            trimmed = trimmed.substring(1, trimmed.length() - 1);
        }
        // Simple regex-free JSON key-value extraction
        String[] tokens = trimmed.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
        for (String token : tokens) {
            String[] parts = token.split(":(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", 2);
            if (parts.length == 2) {
                String key = parts[0].trim().replace("\"", "");
                String value = parts[1].trim().replace("\"", "");
                map.put(key, value);
            }
        }
        return map;
    }

    // =========================================================================
    // PRODUCT CATALOG SEED DATA
    // =========================================================================

    public static Product findProductById(int id) {
        for (Product p : catalog) {
            if (p.getId() == id) {
                return p;
            }
        }
        return null;
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();
            try {
                return Double.parseDouble(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid numeric amount.");
            }
        }
    }

    private static int parseInt(String s, int defaultVal) {
        if (s == null) return defaultVal;
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return defaultVal;
        }
    }

    private static List<Product> buildCatalog() {
        List<Product> list = new ArrayList<>();
        int id = 1;

        // --- 1. Electronics ---
        list.add(new Product(id++, "Laptop Pro 15", "Electronics", 55000, 5,
                "study,office,programming,engineering", "lightweight,fast,premium",
                "High-performance 15-inch laptop featuring Intel Core i7, 16GB RAM, and 512GB NVMe SSD.", 4.8,
                "https://images.unsplash.com/photo-1496181133206-80ce9b88a853?w=500&auto=format&fit=crop&q=80"));

        list.add(new Product(id++, "Budget Laptop 14", "Electronics", 32000, 8,
                "study,office,browsing,remote work", "budget,lightweight,reliable",
                "Affordable and efficient laptop ideal for college coursework, online classes, and daily productivity.", 4.4,
                "https://images.unsplash.com/photo-1525547719571-a2d4ac8945e2?w=500&auto=format&fit=crop&q=80"));

        list.add(new Product(id++, "Ultra HD 4K Smart TV 43-inch", "Electronics", 28000, 4,
                "entertainment,home,gaming,movies", "large-screen,premium,hdr",
                "Stunning 43-inch 4K HDR display with built-in streaming apps and immersive Dolby Audio.", 4.6,
                "https://images.unsplash.com/photo-1593359677879-a4bb92f829d1?w=500&auto=format&fit=crop&q=80"));

        list.add(new Product(id++, "Wireless Noise-Canceling Headphones", "Electronics", 4999, 15,
                "music,study,office,travel,commute", "wireless,comfortable,noise-canceling",
                "Over-ear active noise-canceling headphones with 40-hour battery life and deep bass tuning.", 4.7,
                "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=500&auto=format&fit=crop&q=80"));

        // --- 2. Gadgets ---
        list.add(new Product(id++, "True Wireless Earbuds Pro", "Gadgets", 2499, 22,
                "music,travel,gym,running,calls", "compact,wireless,budget,waterproof",
                "Sleek wireless earbuds with touch controls, instant pairing, and IPX5 sweat resistance.", 4.6,
                "https://images.unsplash.com/photo-1590658268037-6bf12165a8df?w=500&auto=format&fit=crop&q=80"));

        list.add(new Product(id++, "Smart Fitness Band 8", "Gadgets", 1999, 18,
                "fitness,gym,health,running,sports", "lightweight,waterproof,budget,durable",
                "Monitors heart rate, SpO2, sleep stages, and 30+ workout modes with a crisp AMOLED display.", 4.5,
                "https://images.unsplash.com/photo-1575311373937-040b8e1fd5b6?w=500&auto=format&fit=crop&q=80"));

        list.add(new Product(id++, "Smartwatch Active GPS", "Gadgets", 4499, 12,
                "fitness,health,travel,outdoor,commute", "premium,durable,gps,waterproof",
                "Rugged GPS smartwatch with Bluetooth calling, animated workouts, and 14-day battery life.", 4.7,
                "https://images.unsplash.com/photo-1508685096489-7aacd43bd3b1?w=500&auto=format&fit=crop&q=80"));

        list.add(new Product(id++, "Fast Charging Power Bank 20000mAh", "Gadgets", 1499, 30,
                "travel,office,emergency,commute", "compact,budget,durable,fast-charging",
                "Triple output high-capacity power bank with 22.5W two-way fast charging for phones and tablets.", 4.5,
                "https://images.unsplash.com/photo-1609091839311-d5365f9ff1c5?w=500&auto=format&fit=crop&q=80"));

        // --- 3. Fashion ---
        list.add(new Product(id++, "Comfort Athletic Sneakers", "Fashion", 1899, 16,
                "casual,gym,running,college,sports", "comfortable,durable,breathable,lightweight",
                "Lightweight cushioned running sneakers engineered with breathable mesh upper and memory foam soles.", 4.6,
                "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=500&auto=format&fit=crop&q=80"));

        list.add(new Product(id++, "Classic Formal Oxford Shirt", "Fashion", 899, 25,
                "office,formal,interview,presentation", "premium,comfortable,cotton,wrinkle-free",
                "100% premium combed cotton slim-fit shirt with wrinkle-resistant finish for professional elegance.", 4.4,
                "https://images.unsplash.com/photo-1596755094514-f87e34085b2c?w=500&auto=format&fit=crop&q=80"));

        list.add(new Product(id++, "Vintage Denim Jacket", "Fashion", 2199, 10,
                "casual,winter,outing,party,college", "trendy,durable,stylish,cotton",
                "Timeless stonewashed denim jacket crafted with heavy-duty brass buttons and deep side pockets.", 4.7,
                "https://images.unsplash.com/photo-1551028719-00167b16eac5?w=500&auto=format&fit=crop&q=80"));

        list.add(new Product(id++, "Everyday Cotton Polo T-Shirt", "Fashion", 599, 35,
                "casual,daily wear,outing,summer", "budget,comfortable,soft,breathable",
                "Breathable pique knit cotton polo t-shirt available in versatile solid tones for daily casual comfort.", 4.3,
                "https://images.unsplash.com/photo-1581655353564-df123a1eb820?w=500&auto=format&fit=crop&q=80"));

        // --- 4. Home ---
        list.add(new Product(id++, "Ergonomic Study & Office Table", "Home", 3499, 7,
                "study,office,work from home", "durable,compact,wooden,sturdy",
                "Modern engineered wood study desk with integrated drawer storage and cable management grommet.", 4.6,
                "https://images.unsplash.com/photo-1518455027359-f3f8164ba6bd?w=500&auto=format&fit=crop&q=80"));

        list.add(new Product(id++, "Eye-Care LED Desk Lamp", "Home", 699, 20,
                "study,office,reading,night", "budget,compact,energy-saving,flexible",
                "Touch-sensitive flicker-free desk lamp with 3 color temperatures and 5 brightness levels.", 4.5,
                "https://images.unsplash.com/photo-1507473885765-e6ed057f782c?w=500&auto=format&fit=crop&q=80"));

        list.add(new Product(id++, "5-Tier Wooden Bookshelf", "Home", 2799, 6,
                "study,home,organization,decor", "durable,spacious,wooden",
                "Vertical multi-shelf display organizer crafted from high-strength particle board.", 4.4,
                "https://images.unsplash.com/photo-1594671581654-2785a5cf34d2?w=500&auto=format&fit=crop&q=80"));

        // --- 5. Kitchen ---
        list.add(new Product(id++, "Rapid Boil Electric Kettle 1.8L", "Kitchen", 1199, 18,
                "cooking,hostel,coffee,tea,quick", "compact,budget,fast,stainless-steel",
                "1500W stainless steel kettle with automatic shut-off and boil-dry protection.", 4.7,
                "https://images.unsplash.com/photo-1588854337236-6889d631faa8?w=500&auto=format&fit=crop&q=80"));

        list.add(new Product(id++, "Heavy-Duty Mixer Grinder 750W", "Kitchen", 2599, 10,
                "cooking,home,daily,grinding", "durable,premium,powerful",
                "High-torque 750W copper motor with 3 stainless steel jars for dry and wet culinary grinding.", 4.5,
                "https://images.unsplash.com/photo-1574269909862-7e1d70bb8078?w=500&auto=format&fit=crop&q=80"));

        list.add(new Product(id++, "Granite Non-Stick Cookware Set (3 Pcs)", "Kitchen", 1899, 14,
                "cooking,home,healthy,diet", "durable,budget,non-stick,easy-clean",
                "PFOA-free 5-layer granite coating cookware set including frying pan, kadai with glass lid, and tawa.", 4.6,
                "https://images.unsplash.com/photo-1584990347449-399f69747d6e?w=500&auto=format&fit=crop&q=80"));

        // --- 6. Essentials ---
        list.add(new Product(id++, "Waterproof College & Travel Backpack", "Essentials", 1299, 20,
                "college,travel,study,office,commute", "durable,budget,waterproof,spacious",
                "Multi-compartment backpack with padded 15.6-inch laptop sleeve and hidden anti-theft pocket.", 4.7,
                "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?w=500&auto=format&fit=crop&q=80"));

        list.add(new Product(id++, "Insulated Stainless Steel Water Bottle 1L", "Essentials", 399, 35,
                "college,gym,travel,office,sports", "compact,budget,durable,insulated",
                "Double-wall vacuum insulated flask keeping drinks cold for 24 hours or hot for 12 hours.", 4.6,
                "https://images.unsplash.com/photo-1602143407151-7111542de6e8?w=500&auto=format&fit=crop&q=80"));

        list.add(new Product(id++, "Windproof Automatic Travel Umbrella", "Essentials", 449, 28,
                "travel,daily,rain,sun,commute", "compact,budget,durable,windproof",
                "Compact folding umbrella with one-button auto open/close mechanism and Teflon water-repellent canopy.", 4.4,
                "https://images.unsplash.com/photo-1534447677768-be436bb09401?w=500&auto=format&fit=crop&q=80"));

        return list;
    }
}