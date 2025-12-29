package dao;

import model.Order;
import model.OrderItem;
import util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {
    
    public boolean create(Order order) throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);
            
            String orderSql = """
                INSERT INTO orders (customer_id, customer_name, customer_phone, 
                    customer_address, total_amount, discount, tax, final_amount, 
                    status, created_by)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
            
            int orderId;
            try (PreparedStatement stmt = conn.prepareStatement(orderSql, 
                                        Statement.RETURN_GENERATED_KEYS)) {
                stmt.setObject(1, order.getCustomerId());
                stmt.setString(2, order.getCustomerName());
                stmt.setString(3, order.getCustomerPhone());
                stmt.setString(4, order.getCustomerAddress());
                stmt.setBigDecimal(5, order.getTotalAmount());
                stmt.setBigDecimal(6, order.getDiscount());
                stmt.setBigDecimal(7, order.getTax());
                stmt.setBigDecimal(8, order.getFinalAmount());
                stmt.setString(9, order.getStatus());
                stmt.setInt(10, order.getCreatedBy());
                
                stmt.executeUpdate();
                
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    orderId = rs.getInt(1);
                    order.setId(orderId);
                } else {
                    throw new SQLException("Không thể tạo đơn hàng");
                }
            }
            
            String itemSql = """
                INSERT INTO order_items (order_id, product_id, product_name, 
                    quantity, unit_price, cost_price, subtotal)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
            
            try (PreparedStatement stmt = conn.prepareStatement(itemSql)) {
                for (OrderItem item : order.getItems()) {
                    stmt.setInt(1, orderId);
                    stmt.setInt(2, item.getProductId());
                    stmt.setString(3, item.getProductName());
                    stmt.setInt(4, item.getQuantity());
                    stmt.setBigDecimal(5, item.getUnitPrice());
                    stmt.setBigDecimal(6, item.getCostPrice());
                    stmt.setBigDecimal(7, item.getSubtotal());
                    stmt.addBatch();
                }
                stmt.executeBatch();
            }
            
            conn.commit();
            return true;
            
        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback();
            }
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
            }
        }
    }
    
    public Order findById(int id) throws SQLException {
        String sql = "SELECT * FROM orders WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                Order order = mapResultSetToOrder(rs);
                order.setItems(findOrderItems(id));
                return order;
            }
        }
        return null;
    }
    
    public List<Order> findAll() throws SQLException {
        String sql = "SELECT * FROM orders ORDER BY created_at DESC";
        List<Order> orders = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Order order = mapResultSetToOrder(rs);
                order.setItems(findOrderItems(order.getId()));
                orders.add(order);
            }
        }
        return orders;
    }
    
    public List<Order> findByDateRange(String startDate, String endDate) 
            throws SQLException {
        String sql = """
            SELECT * FROM orders 
            WHERE DATE(created_at) BETWEEN ? AND ?
            ORDER BY created_at DESC
            """;
        
        List<Order> orders = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, startDate);
            stmt.setString(2, endDate);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Order order = mapResultSetToOrder(rs);
                orders.add(order);
            }
            for (Order order : orders) {
                order.setItems(findOrderItems(order.getId()));
            }
        }
        return orders;
    }
    
    public List<Order> findByStatus(String status) throws SQLException {
        String sql = "SELECT * FROM orders WHERE status = ? ORDER BY created_at DESC";
        List<Order> orders = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, status);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                orders.add(mapResultSetToOrder(rs));
            }

            for (Order order : orders) {
                order.setItems(findOrderItems(order.getId()));
            }
        }
        return orders;
    }
    
    public boolean updateStatus(int orderId, String status) throws SQLException {
        String sql = "UPDATE orders SET status = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, status);
            stmt.setInt(2, orderId);
            
            return stmt.executeUpdate() > 0;
        }
    }
    
    private List<OrderItem> findOrderItems(int orderId) throws SQLException {
        String sql = "SELECT * FROM order_items WHERE order_id = ?";
        List<OrderItem> items = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, orderId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    OrderItem item = new OrderItem();
                    item.setId(rs.getInt("id"));
                    item.setOrderId(rs.getInt("order_id"));
                    item.setProductId(rs.getInt("product_id"));
                    item.setProductName(rs.getString("product_name"));
                    item.setUnitPrice(rs.getBigDecimal("unit_price"));
                    item.setCostPrice(rs.getBigDecimal("cost_price"));
                    item.setQuantity(rs.getInt("quantity"));
                    item.setSubtotal(rs.getBigDecimal("subtotal"));
                    items.add(item);
                }
            }
        }
        return items;
    }

    
    private Order mapResultSetToOrder(ResultSet rs) throws SQLException {
        Order order = new Order();
        order.setId(rs.getInt("id"));
        order.setCustomerId((Integer) rs.getObject("customer_id"));
        order.setCustomerName(rs.getString("customer_name"));
        order.setCustomerPhone(rs.getString("customer_phone"));
        order.setCustomerAddress(rs.getString("customer_address"));
        order.setTotalAmount(rs.getBigDecimal("total_amount"));
        order.setDiscount(rs.getBigDecimal("discount"));
        order.setTax(rs.getBigDecimal("tax"));
        order.setFinalAmount(rs.getBigDecimal("final_amount"));
        order.setStatus(rs.getString("status"));
        order.setCreatedBy(rs.getInt("created_by"));
        
        Timestamp created = rs.getTimestamp("created_at");
        if (created != null) {
            order.setCreatedAt(created.toLocalDateTime());
        }
        
        Timestamp updated = rs.getTimestamp("updated_at");
        if (updated != null) {
            order.setUpdatedAt(updated.toLocalDateTime());
        }
        
        return order;
    }
}
