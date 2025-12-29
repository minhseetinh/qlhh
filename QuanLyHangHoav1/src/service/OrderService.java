package service;

import dao.OrderDAO;
import dao.ProductDAO;
import model.Order;
import model.OrderItem;
import model.Product;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class OrderService {
    private OrderDAO orderDAO;
    private ProductDAO productDAO;
    
    public OrderService() {
        this.orderDAO = new OrderDAO();
        this.productDAO = new ProductDAO();
    }
    
    public boolean createOrder(Order order) throws SQLException, InsufficientStockException {
        validateStock(order.getItems());
        calculateOrderTotals(order);
        
        boolean success = orderDAO.create(order);
        
        if (success) {
            for (OrderItem item : order.getItems()) {
                productDAO.updateQuantity(item.getProductId(), -item.getQuantity());
            }
        }
        
        return success;
    }
    
    public boolean updateOrderStatus(int orderId, String status) throws SQLException {
        Order order = orderDAO.findById(orderId);
        if (order == null) {
            throw new SQLException("Đơn hàng không tồn tại");
        }
        
        if ("CANCELLED".equals(status) && 
            ("PAID".equals(order.getStatus()) || "COMPLETED".equals(order.getStatus()))) {
            for (OrderItem item : order.getItems()) {
                productDAO.updateQuantity(item.getProductId(), item.getQuantity());
            }
        }
        
        return orderDAO.updateStatus(orderId, status);
    }
    
    public List<Order> getOrdersByDateRange(String startDate, String endDate) throws SQLException {
        return orderDAO.findByDateRange(startDate, endDate);
    }
    
    public List<Order> getOrdersByStatus(String status) throws SQLException {
        return orderDAO.findByStatus(status);
    }
    
    public Order getOrderById(int id) throws SQLException {
        return orderDAO.findById(id);
    }
    
    private void validateStock(List<OrderItem> items) throws SQLException, InsufficientStockException {
        for (OrderItem item : items) {
            Product product = productDAO.findById(item.getProductId());
            
            if (product == null) {
                throw new SQLException("Sản phẩm không tồn tại: " + item.getProductName());
            }
            
            if (product.getQuantity() < item.getQuantity()) {
                throw new InsufficientStockException(
                    String.format("Sản phẩm '%s' không đủ hàng. Tồn kho: %d, Yêu cầu: %d",
                        product.getName(), product.getQuantity(), item.getQuantity())
                );
            }
        }
    }
    
    private void calculateOrderTotals(Order order) {
        BigDecimal total = BigDecimal.ZERO;
        
        for (OrderItem item : order.getItems()) {
            BigDecimal subtotal = item.getUnitPrice()
                .multiply(BigDecimal.valueOf(item.getQuantity()));
            item.setSubtotal(subtotal);
            total = total.add(subtotal);
        }
        
        order.setTotalAmount(total);
        
        BigDecimal finalAmount = total
            .subtract(order.getDiscount())
            .add(order.getTax());
        
        order.setFinalAmount(finalAmount);
    }
    
    public static class InsufficientStockException extends Exception {
        /**
		 * 
		 */
		private static final long serialVersionUID = 1L;

		public InsufficientStockException(String message) {
            super(message);
        }
    }
}