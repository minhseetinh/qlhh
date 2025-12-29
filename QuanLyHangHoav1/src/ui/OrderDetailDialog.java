package ui;

import model.Order;
import model.OrderItem;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;

public class OrderDetailDialog extends JDialog {
    private Order order;
    
    public OrderDetailDialog(Frame parent, Order order) {
        super(parent, "Chi tiết đơn hàng #" + order.getId(), true);
        this.order = order;
        initComponents();
    }
    
    private void initComponents() {
        setSize(700, 500);
        setLocationRelativeTo(getParent());
        
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        JPanel infoPanel = new JPanel(new GridLayout(0, 2, 10, 5));
        infoPanel.setBorder(BorderFactory.createTitledBorder("Thông tin đơn hàng"));
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        
        addInfoRow(infoPanel, "Mã đơn hàng:", "#" + order.getId());
        addInfoRow(infoPanel, "Khách hàng:", order.getCustomerName());
        addInfoRow(infoPanel, "Số điện thoại:", order.getCustomerPhone());
        addInfoRow(infoPanel, "Địa chỉ:", order.getCustomerAddress());
        addInfoRow(infoPanel, "Trạng thái:", order.getStatusText());
        addInfoRow(infoPanel, "Ngày tạo:", 
            order.getCreatedAt().format(formatter));
        
        JPanel itemsPanel = new JPanel(new BorderLayout());
        itemsPanel.setBorder(BorderFactory.createTitledBorder("Chi tiết sản phẩm"));
        
        String[] columns = {"Sản phẩm", "Đơn giá", "Số lượng", "Thành tiền"};
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        JTable itemsTable = new JTable(tableModel);
        itemsTable.setRowHeight(25);
        
        for (OrderItem item : order.getItems()) {
            tableModel.addRow(new Object[]{
                item.getProductName(),
                String.format("%,d VNĐ", item.getUnitPrice().longValue()),
                item.getQuantity(),
                String.format("%,d VNĐ", item.getSubtotal().longValue())
            });
        }
        
        itemsPanel.add(new JScrollPane(itemsTable), BorderLayout.CENTER);
        
        JPanel paymentPanel = new JPanel(new GridLayout(0, 2, 10, 5));
        paymentPanel.setBorder(BorderFactory.createTitledBorder("Thanh toán"));
        
        addInfoRow(paymentPanel, "Tổng tiền:", 
            String.format("%,d VNĐ", order.getTotalAmount().longValue()));
        addInfoRow(paymentPanel, "Giảm giá:", 
            String.format("%,d VNĐ", order.getDiscount().longValue()));
        addInfoRow(paymentPanel, "Thuế:", 
            String.format("%,d VNĐ", order.getTax().longValue()));
        
        JLabel finalLabel = new JLabel(
            String.format("%,d VNĐ", order.getFinalAmount().longValue()));
        finalLabel.setFont(new Font("Arial", Font.BOLD, 16));
        finalLabel.setForeground(new Color(46, 204, 113));
        
        paymentPanel.add(new JLabel("Thành tiền:"));
        paymentPanel.add(finalLabel);
        
        JPanel topPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        topPanel.add(infoPanel);
        topPanel.add(paymentPanel);
        
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(itemsPanel, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton closeBtn = new JButton("Đóng");
        closeBtn.setPreferredSize(new Dimension(100, 30));
        closeBtn.addActionListener(e -> dispose());
        buttonPanel.add(closeBtn);
        
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private void addInfoRow(JPanel panel, String label, String value) {
        JLabel lblLabel = new JLabel(label);
        lblLabel.setFont(new Font("Arial", Font.BOLD, 12));
        panel.add(lblLabel);
        
        JLabel lblValue = new JLabel(value != null ? value : "N/A");
        panel.add(lblValue);
    }
}