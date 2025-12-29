package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Product {
    private int id;
    private String name;
    private String sku;
    private BigDecimal sellingPrice;
    private BigDecimal costPrice;
    private int quantity;
    private int categoryId;
    private String categoryName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String imagePath;
    
    public Product() {}
    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
    
    public Product(String name, String sku, BigDecimal sellingPrice, 
                   BigDecimal costPrice, int quantity, int categoryId) {
        this.name = name;
        this.sku = sku;
        this.sellingPrice = sellingPrice;
        this.costPrice = costPrice;
        this.quantity = quantity;
        this.categoryId = categoryId;
    }
    
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }
    
    public BigDecimal getSellingPrice() { return sellingPrice; }
    public void setSellingPrice(BigDecimal sellingPrice) { 
        this.sellingPrice = sellingPrice; 
    }
    
    public BigDecimal getCostPrice() { return costPrice; }
    public void setCostPrice(BigDecimal costPrice) { 
        this.costPrice = costPrice; 
    }
    
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    
    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }
    
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { 
        this.categoryName = categoryName; 
    }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { 
        this.createdAt = createdAt; 
    }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { 
        this.updatedAt = updatedAt; 
    }
    
    public boolean isLowStock() {
        return quantity < 50;
    }
    
    public BigDecimal calculateProfit(int soldQuantity) {
        return sellingPrice.subtract(costPrice)
               .multiply(BigDecimal.valueOf(soldQuantity));
    }
    
    @Override
    public String toString() {
        return String.format("%s (%s) - Tồn: %d", name, sku, quantity);
    }
}