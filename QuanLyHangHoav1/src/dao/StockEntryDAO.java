package dao;

import model.StockEntry;
import util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StockEntryDAO {
    
    public boolean create(StockEntry entry) throws SQLException {
        String sql = """
            INSERT INTO stock_entries (product_id, quantity, cost_price, note, created_by)
            VALUES (?, ?, ?, ?, ?)
            """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, 
                                     Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, entry.getProductId());
            stmt.setInt(2, entry.getQuantity());
            stmt.setBigDecimal(3, entry.getCostPrice());
            stmt.setString(4, entry.getNote());
            stmt.setInt(5, entry.getCreatedBy());
            
            int affected = stmt.executeUpdate();
            
            if (affected > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        entry.setId(rs.getInt(1));
                    }
                }
                return true;
            }
        }
        return false;
    }
    
    public List<StockEntry> findAll() throws SQLException {
        String sql = """
            SELECT se.*, p.name as product_name, u.full_name as created_by_name
            FROM stock_entries se
            JOIN products p ON se.product_id = p.id
            JOIN users u ON se.created_by = u.id
            ORDER BY se.created_at DESC
            """;
        
        List<StockEntry> entries = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                entries.add(mapResultSetToStockEntry(rs));
            }
        }
        return entries;
    }
    
    public List<StockEntry> findByProduct(int productId) throws SQLException {
        String sql = """
            SELECT se.*, p.name as product_name, u.full_name as created_by_name
            FROM stock_entries se
            JOIN products p ON se.product_id = p.id
            JOIN users u ON se.created_by = u.id
            WHERE se.product_id = ?
            ORDER BY se.created_at DESC
            """;
        
        List<StockEntry> entries = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, productId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                entries.add(mapResultSetToStockEntry(rs));
            }
        }
        return entries;
    }
    
    public List<StockEntry> findByDateRange(String startDate, String endDate) 
            throws SQLException {
        String sql = """
            SELECT se.*, p.name as product_name, u.full_name as created_by_name
            FROM stock_entries se
            JOIN products p ON se.product_id = p.id
            JOIN users u ON se.created_by = u.id
            WHERE DATE(se.created_at) BETWEEN ? AND ?
            ORDER BY se.created_at DESC
            """;
        
        List<StockEntry> entries = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, startDate);
            stmt.setString(2, endDate);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                entries.add(mapResultSetToStockEntry(rs));
            }
        }
        return entries;
    }
    
    private StockEntry mapResultSetToStockEntry(ResultSet rs) throws SQLException {
        StockEntry entry = new StockEntry();
        entry.setId(rs.getInt("id"));
        entry.setProductId(rs.getInt("product_id"));
        entry.setProductName(rs.getString("product_name"));
        entry.setQuantity(rs.getInt("quantity"));
        entry.setCostPrice(rs.getBigDecimal("cost_price"));
        entry.setNote(rs.getString("note"));
        entry.setCreatedBy(rs.getInt("created_by"));
        entry.setCreatedByName(rs.getString("created_by_name"));
        
        Timestamp created = rs.getTimestamp("created_at");
        if (created != null) {
            entry.setCreatedAt(created.toLocalDateTime());
        }
        
        return entry;
    }
}
