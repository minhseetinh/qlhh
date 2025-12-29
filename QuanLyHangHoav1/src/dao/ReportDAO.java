package dao;

import model.ReportData;
import util.DatabaseConnection;
import java.math.BigDecimal;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;

public class ReportDAO {
    
    public ReportData getInventoryReport() throws SQLException {
        ReportData data = new ReportData();
        
        String sql = """
            SELECT p.*, c.name as category_name,
                   (p.quantity * p.selling_price) as total_value
            FROM products p
            LEFT JOIN categories c ON p.category_id = c.id
            ORDER BY p.quantity ASC
            """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            int totalProducts = 0;
            int lowStockCount = 0;
            BigDecimal totalValue = BigDecimal.ZERO;
            
            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                row.put("id", rs.getInt("id"));
                row.put("name", rs.getString("name"));
                row.put("sku", rs.getString("sku"));
                row.put("quantity", rs.getInt("quantity"));
                row.put("selling_price", rs.getBigDecimal("selling_price"));
                row.put("total_value", rs.getBigDecimal("total_value"));
                row.put("category_name", rs.getString("category_name"));
                
                data.addDetail(row);
                totalProducts++;
                
                if (rs.getInt("quantity") < 50) {
                    lowStockCount++;
                }
                
                totalValue = totalValue.add(rs.getBigDecimal("total_value"));
            }
            
            data.addMetadata("totalProducts", totalProducts);
            data.addMetadata("lowStockCount", lowStockCount);
            data.addMetadata("totalValue", totalValue);
        }
        
        return data;
    }
    
    public ReportData getRevenueReport(String startDate, String endDate) 
            throws SQLException {
        ReportData data = new ReportData();
        
        // Summary
        String summarySql = """
            SELECT 
                COUNT(DISTINCT o.id) as order_count,
                COALESCE(SUM(o.final_amount), 0) as total_revenue,
                COALESCE(SUM(oi.cost_price * oi.quantity), 0) as total_cost
            FROM orders o
            LEFT JOIN order_items oi ON o.id = oi.order_id
            WHERE o.status IN ('PAID', 'COMPLETED')
              AND DATE(o.created_at) BETWEEN ? AND ?
            """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(summarySql)) {
            
            stmt.setString(1, startDate);
            stmt.setString(2, endDate);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                BigDecimal revenue = rs.getBigDecimal("total_revenue");
                BigDecimal cost = rs.getBigDecimal("total_cost");
                BigDecimal profit = revenue.subtract(cost);
                
                data.addMetadata("orderCount", rs.getInt("order_count"));
                data.addMetadata("totalRevenue", revenue);
                data.addMetadata("totalCost", cost);
                data.addMetadata("totalProfit", profit);
            }
        }
        
        // Details by date
        String detailSql = """
            SELECT 
                DATE(o.created_at) as date,
                COUNT(DISTINCT o.id) as order_count,
                COALESCE(SUM(o.final_amount), 0) as revenue,
                COALESCE(SUM(oi.cost_price * oi.quantity), 0) as cost
            FROM orders o
            LEFT JOIN order_items oi ON o.id = oi.order_id
            WHERE o.status IN ('PAID', 'COMPLETED')
              AND DATE(o.created_at) BETWEEN ? AND ?
            GROUP BY DATE(o.created_at)
            ORDER BY date DESC
            """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(detailSql)) {
            
            stmt.setString(1, startDate);
            stmt.setString(2, endDate);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                row.put("date", rs.getDate("date"));
                row.put("order_count", rs.getInt("order_count"));
                row.put("revenue", rs.getBigDecimal("revenue"));
                row.put("cost", rs.getBigDecimal("cost"));
                data.addDetail(row);
            }
        }
        
        return data;
    }
    
    public ReportData getTopSellingProducts(String startDate, String endDate, int limit) 
            throws SQLException {
        ReportData data = new ReportData();
        
        String sql = """
            SELECT 
                oi.product_name,
                SUM(oi.quantity) as total_sold,
                SUM(oi.subtotal) as revenue,
                SUM((oi.unit_price - oi.cost_price) * oi.quantity) as profit
            FROM order_items oi
            JOIN orders o ON oi.order_id = o.id
            WHERE o.status IN ('PAID', 'COMPLETED')
              AND DATE(o.created_at) BETWEEN ? AND ?
            GROUP BY oi.product_name
            ORDER BY total_sold DESC
            LIMIT ?
            """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, startDate);
            stmt.setString(2, endDate);
            stmt.setInt(3, limit);
            
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                row.put("product_name", rs.getString("product_name"));
                row.put("total_sold", rs.getInt("total_sold"));
                row.put("revenue", rs.getBigDecimal("revenue"));
                row.put("profit", rs.getBigDecimal("profit"));
                data.addDetail(row);
            }
        }
        
        return data;
    }
    
    public ReportData getLowStockProducts() throws SQLException {
        ReportData data = new ReportData();
        
        String sql = """
            SELECT p.sku, p.name, p.quantity, c.name as category_name
            FROM products p
            LEFT JOIN categories c ON p.category_id = c.id
            WHERE p.quantity < 50
            ORDER BY p.quantity ASC
            """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                row.put("sku", rs.getString("sku"));
                row.put("name", rs.getString("name"));
                row.put("quantity", rs.getInt("quantity"));
                row.put("category_name", rs.getString("category_name"));
                data.addDetail(row);
            }
        }
        
        return data;
    }
}