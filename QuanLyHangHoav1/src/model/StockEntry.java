package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class StockEntry {
    private int id;
    private int productId;
    private String productName;
    private int quantity;
    private BigDecimal costPrice;
    private String note;
    private int createdBy;
    private String createdByName;
    private LocalDateTime createdAt;
    
    public StockEntry() {}
    
    public StockEntry(int productId, int quantity, BigDecimal costPrice, 
                      String note, int createdBy) {
        this.productId = productId;
        this.quantity = quantity;
        this.costPrice = costPrice;
        this.note = note;
        this.createdBy = createdBy;
    }
    
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }
    
    public String getProductName() { return productName; }
    public void setProductName(String productName) { 
        this.productName = productName; 
    }
    
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    
    public BigDecimal getCostPrice() { return costPrice; }
    public void setCostPrice(BigDecimal costPrice) { 
        this.costPrice = costPrice; 
    }
    
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    
    public int getCreatedBy() { return createdBy; }
    public void setCreatedBy(int createdBy) { this.createdBy = createdBy; }
    
    public String getCreatedByName() { return createdByName; }
    public void setCreatedByName(String createdByName) { 
        this.createdByName = createdByName; 
    }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { 
        this.createdAt = createdAt; 
    }
    
    public BigDecimal getTotalValue() {
        return costPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
