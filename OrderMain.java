package main;

import model.Order;
import model.OrderItem;
import service.OrderService;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class OrderMain {
        private static final OrderService orderService = new OrderService();
        private static final Scanner scanner = new Scanner(System.in);

        public static void main(String[] args) {
            System.out.println("   🏥  Medical Store – Order Management     ");

            boolean running = true;
            while (running) {
                printMenu();
                int choice = readInt("Enter your choice: ");

                switch (choice) {
                    case 1 -> placeOrder();
                    case 2 -> viewOrderById();
                    case 3 -> viewOrdersByUser();
                    case 4 -> viewAllOrders();
                    case 5 -> updateOrderStatus();
                    case 6 -> cancelOrder();
                    case 7 -> deleteOrder();
                    case 0 -> {
                        System.out.println("👋 Exiting Order Management. Goodbye!");
                        running = false;
                    }
                    default -> System.out.println("⚠️  Invalid choice. Please try again.");
                }
                System.out.println();
            }
            scanner.close();
        }

        private static void printMenu() {
            System.out.println("--------------------------------------------");
            System.out.println("  1. Place New Order");
            System.out.println("  2. View Order by ID");
            System.out.println("  3. View My Orders (by User ID)");
            System.out.println("  4. View All Orders (Admin)");
            System.out.println("  5. Update Order Status");
            System.out.println("  6. Cancel Order");
            System.out.println("  7. Delete Order Record");
            System.out.println("  0. Exit");
            System.out.println("--------------------------------------------");
        }

        // ─────────────────────────────────────────────
        // 1. Place Order
        // ─────────────────────────────────────────────
        private static void placeOrder() {
            System.out.println("\n📦 === Place New Order ===");
            int userId = readInt("Enter User ID: ");

            System.out.print("Enter Shipping Address: ");
            scanner.nextLine();
            String address = scanner.nextLine();

            List<OrderItem> items = new ArrayList<>();
            System.out.println("Enter order items (type 'done' to finish):");

            while (true) {
                System.out.print("  Medicine ID (or 'done'): ");
                String input = scanner.nextLine().trim();
                if (input.equalsIgnoreCase("done")) break;

                try {
                    int medicineId = Integer.parseInt(input);
                    System.out.print("  Medicine Name: ");
                    String name = scanner.nextLine();
                    int qty = readInt("  Quantity: ");
                    double price = readDouble("  Unit Price (Rs.): ");

                    OrderItem item = new OrderItem(0, 0, medicineId, name, qty, price);
                    items.add(item);
                    System.out.println("  ✔ Item added. Subtotal: Rs. " + item.getSubtotal());
                } catch (NumberFormatException e) {
                    System.out.println("  ⚠️  Invalid input, skipping.");
                }
            }

            Order order = new Order();
            order.setUserId(userId);
            order.setShippingAddress(address);
            order.setOrderItems(items);

            boolean success = orderService.placeOrder(order);
            if (success) {
                System.out.println("🎉 Order placed! Total: Rs. " + order.getTotalAmount());
            }
        }

        // ─────────────────────────────────────────────
        // 2. View Order by ID
        // ─────────────────────────────────────────────
        private static void viewOrderById() {
            System.out.println("\n🔍 === View Order by ID ===");
            int orderId = readInt("Enter Order ID: ");
            Order order = orderService.viewOrder(orderId);

            if (order != null) {
                printOrderDetails(order);
            }
        }

        // ─────────────────────────────────────────────
        // 3. View Orders by User
        // ─────────────────────────────────────────────
        private static void viewOrdersByUser() {
            System.out.println("\n👤 === My Orders ===");
            int userId = readInt("Enter User ID: ");
            List<Order> orders = orderService.viewOrdersByUser(userId);

            if (!orders.isEmpty()) {
                System.out.println("Orders found: " + orders.size());
                for (Order o : orders) {
                    System.out.println(" → " + o);
                }
            }
        }

        // ─────────────────────────────────────────────
        // 4. View All Orders (Admin)
        // ─────────────────────────────────────────────
        private static void viewAllOrders() {
            System.out.println("\n📋 === All Orders (Admin View) ===");
            List<Order> orders = orderService.viewAllOrders();

            if (orders.isEmpty()) {
                System.out.println("No orders found.");
            } else {
                System.out.printf("%-10s %-10s %-15s %-12s %-10s%n",
                        "OrderID", "UserID", "Status", "Total(Rs.)", "Date");
                System.out.println("-".repeat(60));
                for (Order o : orders) {
                    System.out.printf("%-10d %-10d %-15s %-10.2f %-10s%n",
                            o.getOrderId(), o.getUserId(), o.getStatus(),
                            o.getTotalAmount(), o.getOrderDate());
                }
            }
        }

        // ─────────────────────────────────────────────
        // 5. Update Order Status
        // ─────────────────────────────────────────────
        private static void updateOrderStatus() {
            System.out.println("\n✏️  === Update Order Status ===");
            int orderId = readInt("Enter Order ID: ");
            System.out.println("Statuses: PENDING | CONFIRMED | SHIPPED | DELIVERED | CANCELLED");
            System.out.print("Enter new status: ");
            scanner.nextLine();
            String status = scanner.nextLine().trim();
            orderService.updateStatus(orderId, status);
        }

        // ─────────────────────────────────────────────
        // 6. Cancel Order
        // ─────────────────────────────────────────────
        private static void cancelOrder() {
            System.out.println("\n🚫 === Cancel Order ===");
            int orderId = readInt("Enter Order ID to cancel: ");
            orderService.cancelOrder(orderId);
        }

        // ─────────────────────────────────────────────
        // 7. Delete Order
        // ─────────────────────────────────────────────
        private static void deleteOrder() {
            System.out.println("\n🗑️  === Delete Order ===");
            int orderId = readInt("Enter Order ID to delete permanently: ");
            System.out.print("Are you sure? (yes/no): ");
            scanner.nextLine();
            String confirm = scanner.nextLine().trim();
            if (confirm.equalsIgnoreCase("yes")) {
                orderService.deleteOrder(orderId);
            } else {
                System.out.println("Deletion cancelled.");
            }
        }

        // ─────────────────────────────────────────────
        // HELPER – Print order details
        // ─────────────────────────────────────────────
        private static void printOrderDetails(Order order) {
            System.out.println("\n========== Order Details ==========");
            System.out.println("Order ID      : " + order.getOrderId());
            System.out.println("User ID       : " + order.getUserId());
            System.out.println("Order Date    : " + order.getOrderDate());
            System.out.println("Status        : " + order.getStatus());
            System.out.println("Total Amount  : Rs. " + order.getTotalAmount());
            System.out.println("Ship Address  : " + order.getShippingAddress());

            if (order.getOrderItems() != null && !order.getOrderItems().isEmpty()) {
                System.out.println("\n--- Items ---");
                System.out.printf("%-5s %-25s %-8s %-12s %-10s%n",
                        "ID", "Medicine", "Qty", "Unit Price", "Subtotal");
                System.out.println("-".repeat(65));
                for (OrderItem item : order.getOrderItems()) {
                    System.out.printf("%-5d %-25s %-8d Rs.%-9.2f Rs.%.2f%n",
                            item.getMedicineId(), item.getMedicineName(),
                            item.getQuantity(), item.getUnitPrice(), item.getSubtotal());
                }
            }
            System.out.println("===================================");
        }

        // ─────────────────────────────────────────────
        // HELPER – Safe int input
        // ─────────────────────────────────────────────
        private static int readInt(String prompt) {
            while (true) {
                System.out.print(prompt);
                try {
                    int val = Integer.parseInt(scanner.nextLine().trim());
                    return val;
                } catch (NumberFormatException e) {
                    System.out.println("⚠️  Please enter a valid number.");
                }
            }
        }

        // ─────────────────────────────────────────────
        // HELPER – Safe double input
        // ─────────────────────────────────────────────
        private static double readDouble(String prompt) {
            while (true) {
                System.out.print(prompt);
                try {
                    return Double.parseDouble(scanner.nextLine().trim());
                } catch (NumberFormatException e) {
                    System.out.println("⚠️  Please enter a valid decimal number.");
                }
            }
        }
    }

