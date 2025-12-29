package ui;

import dao.ProductDAO;
import model.*;
import service.OrderService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class CreateOrderDialog extends JDialog {
    private ProductDAO productDAO;
    private OrderService orderService;
    private User currentUser;
    private Order order;
    private boolean success = false;
    
    private JTextField customerNameField;
    private JTextField customerPhoneField;
    private JTextArea customerAddressArea;
    private JTable cartTable;
    private DefaultTableModel cartModel;
    private JLabel totalLabel;
    private JTextField discountField;
    private JTextField taxField;
    private JLabel finalLabel;
    
    public CreateOrderDialog(Frame parent, User user) {
        super(parent, "Tạo đơn hàng mới", true);
        this.currentUser = user;
        this.productDAO = new ProductDAO();
        this.orderService = new OrderService();
        this.order = new Order();
        
        initComponents();
    }
    
    private void initComponents() {
        setSize(900, 600);
        setLocationRelativeTo(getParent());
        
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JPanel customerPanel = new JPanel(new GridBagLayout());
        customerPanel.setBorder(BorderFactory.createTitledBorder("Thông tin khách hàng"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.2;
        customerPanel.add(new JLabel("Tên khách:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.8;
        customerNameField = new JTextField();
        customerPanel.add(customerNameField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.2;
        customerPanel.add(new JLabel("SĐT:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.8;
        customerPhoneField = new JTextField();
        customerPanel.add(customerPhoneField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        customerPanel.add(new JLabel("Địa chỉ:"), gbc);
        gbc.gridx = 1;
        customerAddressArea = new JTextArea(2, 20);
        customerPanel.add(new JScrollPane(customerAddressArea), gbc);
        
        JPanel cartPanel = new JPanel(new BorderLayout(5, 5));
        cartPanel.setBorder(BorderFactory.createTitledBorder("Giỏ hàng"));
        
        JPanel cartTopPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addProductBtn = new JButton("Thêm sản phẩm");
        addProductBtn.addActionListener(e -> addProductToCart());
        JButton removeBtn = new JButton("Xóa");
        removeBtn.addActionListener(e -> removeFromCart());
        cartTopPanel.add(addProductBtn);
        cartTopPanel.add(removeBtn);
        
        String[] columns = {"Sản phẩm", "Đơn giá", "Số lượng", "Thành tiền"};
        cartModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 2;
            }
        };
        
        cartTable = new JTable(cartModel);
        cartTable.setRowHeight(25);
        
        cartPanel.add(cartTopPanel, BorderLayout.NORTH);
        cartPanel.add(new JScrollPane(cartTable), BorderLayout.CENTER);
        
        JPanel paymentPanel = new JPanel(new GridBagLayout());
        paymentPanel.setBorder(BorderFactory.createTitledBorder("Thanh toán"));
        gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.5;
        paymentPanel.add(new JLabel("Tổng tiền:"), gbc);
        gbc.gridx = 1;
        totalLabel = new JLabel("0 VNĐ");
        totalLabel.setFont(new Font("Arial", Font.BOLD, 14));
        paymentPanel.add(totalLabel, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        paymentPanel.add(new JLabel("Giảm giá:"), gbc);
        gbc.gridx = 1;
        discountField = new JTextField("0");
        discountField.addActionListener(e -> calculateTotal());
        paymentPanel.add(discountField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        paymentPanel.add(new JLabel("Thuế:"), gbc);
        gbc.gridx = 1;
        taxField = new JTextField("0");
        taxField.addActionListener(e -> calculateTotal());
        paymentPanel.add(taxField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        paymentPanel.add(new JLabel("Thành tiền:"), gbc);
        gbc.gridx = 1;
        finalLabel = new JLabel("0 VNĐ");
        finalLabel.setFont(new Font("Arial", Font.BOLD, 16));
        finalLabel.setForeground(new Color(46, 204, 113));
        paymentPanel.add(finalLabel, gbc);
        
        JButton calculateBtn = new JButton("Tính toán");
        calculateBtn.addActionListener(e -> calculateTotal());
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        paymentPanel.add(calculateBtn, gbc);
        
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(customerPanel, BorderLayout.NORTH);
        topPanel.add(cartPanel, BorderLayout.CENTER);
        
        mainPanel.add(topPanel, BorderLayout.CENTER);
        mainPanel.add(paymentPanel, BorderLayout.EAST);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton saveBtn = new JButton("Lưu đơn hàng");
        saveBtn.setPreferredSize(new Dimension(120, 35));
        saveBtn.addActionListener(e -> saveOrder());
        
        JButton cancelBtn = new JButton("Hủy");
        cancelBtn.setPreferredSize(new Dimension(120, 35));
        cancelBtn.addActionListener(e -> dispose());
        
        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);
        
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private void addProductToCart() {
        try {
            List<Product> products = productDAO.findAll();
            Product selected = (Product) JOptionPane.showInputDialog(this,
                "Chọn sản phẩm:", "Thêm sản phẩm",
                JOptionPane.QUESTION_MESSAGE, null,
                products.toArray(), null);
            
            if (selected != null) {
                String qtyStr = JOptionPane.showInputDialog(this,
                    "Nhập số lượng:", "1");
                
                if (qtyStr != null) {
                    int qty = Integer.parseInt(qtyStr);
                    if (qty <= 0) {
                        JOptionPane.showMessageDialog(this, "Số lượng phải > 0");
                        return;
                    }
                    
                    OrderItem item = new OrderItem(selected.getId(),
                        selected.getName(), qty, selected.getSellingPrice(),
                        selected.getCostPrice());
                    
                    order.addItem(item);
                    
                    cartModel.addRow(new Object[]{
                        item.getProductName(),
                        String.format("%,d", item.getUnitPrice().longValue()),
                        item.getQuantity(),
                        String.format("%,d", item.getSubtotal().longValue())
                    });
                    
                    calculateTotal();
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + e.getMessage());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Số lượng không hợp lệ");
        }
    }
    
    private void removeFromCart() {
        int row = cartTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn sản phẩm cần xóa");
            return;
        }
        
        order.removeItem(row);
        cartModel.removeRow(row);
        calculateTotal();
    }
    
    private void calculateTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (OrderItem item : order.getItems()) {
            total = total.add(item.getSubtotal());
        }
        
        try {
            BigDecimal discount = new BigDecimal(discountField.getText().trim());
            BigDecimal tax = new BigDecimal(taxField.getText().trim());
            
            order.setTotalAmount(total);
            order.setDiscount(discount);
            order.setTax(tax);
            
            BigDecimal finalAmount = total.subtract(discount).add(tax);
            order.setFinalAmount(finalAmount);
            
            totalLabel.setText(String.format("%,d VNĐ", total.longValue()));
            finalLabel.setText(String.format("%,d VNĐ", finalAmount.longValue()));
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Giảm giá/Thuế không hợp lệ");
        }
    }
    
    private void saveOrder() {
        String customerName = customerNameField.getText().trim();
        String customerPhone = customerPhoneField.getText().trim();
        String customerAddress = customerAddressArea.getText().trim();
        
        if (customerName.isEmpty() || customerPhone.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Vui lòng nhập tên và SĐT khách hàng");
            return;
        }
        
        if (order.getItems().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Giỏ hàng trống");
            return;
        }
        
        order.setCustomerName(customerName);
        order.setCustomerPhone(customerPhone);
        order.setCustomerAddress(customerAddress);
        order.setCreatedBy(currentUser.getId());
        order.setStatus("PENDING");
        
        try {
            if (orderService.createOrder(order)) {
                success = true;
                JOptionPane.showMessageDialog(this, "Tạo đơn hàng thành công!");
                dispose();
            }
        } catch (OrderService.InsufficientStockException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                "Lỗi", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + e.getMessage());
        }
    }
    
    public boolean isSuccess() {
        return success;
    }
}