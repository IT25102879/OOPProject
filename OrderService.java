package service;

import dao.OrderDAO;
import model.Order;
import model.OrderItem;

import java.util.Arrays;
import java.util.List;

public class OrderService {
    private final OrderDAO orderDAO;

    // Valid status transitions
    private static final List<String> VALID_STATUSES =
            Arrays.asList("PENDING", "CONFIRMED", "SHIPPED", "DELIVERED", "CANCELLED");

    public OrderService() {
        this.orderDAO = new OrderDAO();
    }

    // ─────────────────────────────────────────────
    // Place a new order (with validation)
    // ─────────────────────────────────────────────
    public boolean placeOrder(Order order) {
        if (order.getUserId() <= 0) {
            System.out.println("❌ Invalid user ID.");
            return false;
        }
        if (order.getOrderItems() == null || order.getOrderItems().isEmpty()) {
            System.out.println("❌ Order must contain at least one item.");
            return false;
        }
        if (order.getShippingAddress() == null || order.getShippingAddress().isBlank()) {
            System.out.println("❌ Shipping address is required.");
            return false;
        }

        // Auto-calculate total amount
        double total = 0;
        for (OrderItem item : order.getOrderItems()) {
            if (item.getQuantity() <= 0) {
                System.out.println("❌ Item quantity must be greater than 0.");
                return false;
            }
            total += item.getSubtotal();
        }
        order.setTotalAmount(total);

        return orderDAO.createOrder(order);
    }

    // ─────────────────────────────────────────────
    // View order details by ID
    // ─────────────────────────────────────────────
    public Order viewOrder(int orderId) {
        Order order = orderDAO.getOrderById(orderId);
        if (order == null) {
            System.out.println("⚠️  No order found with ID: " + orderId);
        }
        return order;
    }

    // ─────────────────────────────────────────────
    // View all orders for a specific user
    // ─────────────────────────────────────────────
    public List<Order> viewOrdersByUser(int userId) {
        List<Order> orders = orderDAO.getOrdersByUserId(userId);
        if (orders.isEmpty()) {
            System.out.println("⚠️  No orders found for User ID: " + userId);
        }
        return orders;
    }

    // ─────────────────────────────────────────────
    // View all orders (admin)
    // ─────────────────────────────────────────────
    public List<Order> viewAllOrders() {
        return orderDAO.getAllOrders();
    }

    // ─────────────────────────────────────────────
    // Update order status (with validation)
    // ─────────────────────────────────────────────
    public boolean updateStatus(int orderId, String newStatus) {
        if (!VALID_STATUSES.contains(newStatus.toUpperCase())) {
            System.out.println("❌ Invalid status. Valid values: " + VALID_STATUSES);
            return false;
        }

        Order existing = orderDAO.getOrderById(orderId);
        if (existing == null) {
            System.out.println("❌ Order not found.");
            return false;
        }
        if ("DELIVERED".equals(existing.getStatus()) || "CANCELLED".equals(existing.getStatus())) {
            System.out.println("❌ Cannot update a " + existing.getStatus() + " order.");
            return false;
        }

        return orderDAO.updateOrderStatus(orderId, newStatus.toUpperCase());
    }

    // ─────────────────────────────────────────────
    // Cancel order (only if PENDING)
    // ─────────────────────────────────────────────
    public boolean cancelOrder(int orderId) {
        Order existing = orderDAO.getOrderById(orderId);
        if (existing == null) {
            System.out.println("❌ Order not found.");
            return false;
        }
        if (!"PENDING".equals(existing.getStatus())) {
            System.out.println("❌ Only PENDING orders can be cancelled. Current status: " + existing.getStatus());
            return false;
        }
        return orderDAO.updateOrderStatus(orderId, "CANCELLED");
    }

    // ─────────────────────────────────────────────
    // Delete order record permanently
    // ─────────────────────────────────────────────
    public boolean deleteOrder(int orderId) {
        return orderDAO.deleteOrder(orderId);
    }
}


