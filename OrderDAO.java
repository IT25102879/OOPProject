package dao;

import model.Order;
import model.OrderItem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

    public class OrderDAO {

        // ─────────────────────────────────────────────
        // CREATE – Place a new order
        // ─────────────────────────────────────────────
        public boolean createOrder(Order order) {
            String orderSQL = "INSERT INTO orders (user_id, order_date, status, total_amount, shipping_address) " +
                    "VALUES (?, NOW(), ?, ?, ?)";
            String itemSQL  = "INSERT INTO order_items (order_id, medicine_id, medicine_name, quantity, unit_price, subtotal) " +
                    "VALUES (?, ?, ?, ?, ?, ?)";

            Connection conn = null;
            try {
                conn = DBConnection.getConnection();
                conn.setAutoCommit(false); // Begin transaction

                // Insert into orders table
                PreparedStatement ps = conn.prepareStatement(orderSQL, Statement.RETURN_GENERATED_KEYS);
                ps.setInt(1, order.getUserId());
                ps.setString(2, "PENDING");
                ps.setDouble(3, order.getTotalAmount());
                ps.setString(4, order.getShippingAddress());
                ps.executeUpdate();

                ResultSet rs = ps.getGeneratedKeys();
                int generatedOrderId = 0;
                if (rs.next()) {
                    generatedOrderId = rs.getInt(1);
                    order.setOrderId(generatedOrderId);
                }

                // Insert each order item
                for (OrderItem item : order.getOrderItems()) {
                    PreparedStatement itemPs = conn.prepareStatement(itemSQL);
                    itemPs.setInt(1, generatedOrderId);
                    itemPs.setInt(2, item.getMedicineId());
                    itemPs.setString(3, item.getMedicineName());
                    itemPs.setInt(4, item.getQuantity());
                    itemPs.setDouble(5, item.getUnitPrice());
                    itemPs.setDouble(6, item.getSubtotal());
                    itemPs.executeUpdate();
                }

                conn.commit(); // Commit transaction
                System.out.println("✅ Order placed successfully. Order ID: " + generatedOrderId);
                return true;

            } catch (SQLException e) {
                System.err.println("❌ Error placing order: " + e.getMessage());
                try { if (conn != null) conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
                return false;
            } finally {
                try { if (conn != null) conn.setAutoCommit(true); } catch (SQLException e) { e.printStackTrace(); }
            }
        }

        // ─────────────────────────────────────────────
        // READ – Get order by ID (with items)
        // ─────────────────────────────────────────────
        public Order getOrderById(int orderId) {
            String orderSQL = "SELECT * FROM orders WHERE order_id = ?";
            String itemSQL  = "SELECT * FROM order_items WHERE order_id = ?";

            try {
                Connection conn = DBConnection.getConnection();

                // Fetch order
                PreparedStatement ps = conn.prepareStatement(orderSQL);
                ps.setInt(1, orderId);
                ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    Order order = mapOrder(rs);

                    // Fetch associated order items
                    PreparedStatement itemPs = conn.prepareStatement(itemSQL);
                    itemPs.setInt(1, orderId);
                    ResultSet itemRs = itemPs.executeQuery();
                    List<OrderItem> items = new ArrayList<>();
                    while (itemRs.next()) {
                        items.add(mapOrderItem(itemRs));
                    }
                    order.setOrderItems(items);
                    return order;
                }

            } catch (SQLException e) {
                System.err.println("❌ Error fetching order: " + e.getMessage());
            }
            return null;
        }

        // ─────────────────────────────────────────────
        // READ – Get all orders for a user
        // ─────────────────────────────────────────────
        public List<Order> getOrdersByUserId(int userId) {
            List<Order> orders = new ArrayList<>();
            String sql = "SELECT * FROM orders WHERE user_id = ? ORDER BY order_date DESC";

            try {
                Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setInt(1, userId);
                ResultSet rs = ps.executeQuery();

                while (rs.next()) {
                    orders.add(mapOrder(rs));
                }

            } catch (SQLException e) {
                System.err.println("❌ Error fetching orders for user: " + e.getMessage());
            }
            return orders;
        }

        // ─────────────────────────────────────────────
        // READ – Get all orders (admin view)
        // ─────────────────────────────────────────────
        public List<Order> getAllOrders() {
            List<Order> orders = new ArrayList<>();
            String sql = "SELECT * FROM orders ORDER BY order_date DESC";

            try {
                Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery();

                while (rs.next()) {
                    orders.add(mapOrder(rs));
                }

            } catch (SQLException e) {
                System.err.println("❌ Error fetching all orders: " + e.getMessage());
            }
            return orders;
        }

        // ─────────────────────────────────────────────
        // UPDATE – Update order status
        // ─────────────────────────────────────────────
        public boolean updateOrderStatus(int orderId, String newStatus) {
            String sql = "UPDATE orders SET status = ? WHERE order_id = ?";

            try {
                Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, newStatus);
                ps.setInt(2, orderId);
                int rows = ps.executeUpdate();

                if (rows > 0) {
                    System.out.println("✅ Order #" + orderId + " status updated to: " + newStatus);
                    return true;
                } else {
                    System.out.println("⚠️  Order #" + orderId + " not found.");
                }

            } catch (SQLException e) {
                System.err.println("❌ Error updating order status: " + e.getMessage());
            }
            return false;
        }

        // ─────────────────────────────────────────────
        // DELETE – Cancel / delete order
        // ─────────────────────────────────────────────
        public boolean deleteOrder(int orderId) {
            String deleteItems = "DELETE FROM order_items WHERE order_id = ?";
            String deleteOrder = "DELETE FROM orders WHERE order_id = ?";

            Connection conn = null;
            try {
                conn = DBConnection.getConnection();
                conn.setAutoCommit(false);

                // Delete order items first (foreign key)
                PreparedStatement ps1 = conn.prepareStatement(deleteItems);
                ps1.setInt(1, orderId);
                ps1.executeUpdate();

                // Delete the order
                PreparedStatement ps2 = conn.prepareStatement(deleteOrder);
                ps2.setInt(1, orderId);
                int rows = ps2.executeUpdate();

                conn.commit();

                if (rows > 0) {
                    System.out.println("✅ Order #" + orderId + " deleted successfully.");
                    return true;
                }

            } catch (SQLException e) {
                System.err.println("❌ Error deleting order: " + e.getMessage());
                try { if (conn != null) conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            } finally {
                try { if (conn != null) conn.setAutoCommit(true); } catch (SQLException e) { e.printStackTrace(); }
            }
            return false;
        }

        // ─────────────────────────────────────────────
        // HELPER – Map ResultSet to Order object
        // ─────────────────────────────────────────────
        private Order mapOrder(ResultSet rs) throws SQLException {
            Order order = new Order();
            order.setOrderId(rs.getInt("order_id"));
            order.setUserId(rs.getInt("user_id"));
            order.setOrderDate(rs.getDate("order_date"));
            order.setStatus(rs.getString("status"));
            order.setTotalAmount(rs.getDouble("total_amount"));
            order.setShippingAddress(rs.getString("shipping_address"));
            return order;
        }

        // ─────────────────────────────────────────────
        // HELPER – Map ResultSet to OrderItem object
        // ─────────────────────────────────────────────
        private OrderItem mapOrderItem(ResultSet rs) throws SQLException {
            OrderItem item = new OrderItem();
            item.setOrderItemId(rs.getInt("order_item_id"));
            item.setOrderId(rs.getInt("order_id"));
            item.setMedicineId(rs.getInt("medicine_id"));
            item.setMedicineName(rs.getString("medicine_name"));
            item.setQuantity(rs.getInt("quantity"));
            item.setUnitPrice(rs.getDouble("unit_price"));
            return item;
        }
    }

