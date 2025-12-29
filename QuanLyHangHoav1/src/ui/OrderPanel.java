package ui;

import dao.OrderDAO;
import model.Order;
import model.User;
import service.OrderService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class OrderPanel extends JPanel {
    private OrderDAO orderDAO;
    private OrderService orderService;
    private User currentUser;
    private JTable orderTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> statusFilter;
    
    public OrderPanel(User user) {
        this.currentUser = user;
        this.orderDAO = new OrderDAO();
        this.orderService = new OrderService();
        initComponents();
        loadOrders();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterPanel.add(new JLabel("Trạng thái:"));
        statusFilter = new JComboBox<>(new String[]{
            "Tất cả", "Chờ xử lý", "Đã thanh toán", "Hoàn thành", "Đã hủy"
        });
        statusFilter.addActionListener(e -> filterOrders());
        filterPanel.add(statusFilter);
        
        JButton refreshBtn = new JButton("Làm mới");
        refreshBtn.addActionListener(e -> loadOrders());
        filterPanel.add(refreshBtn);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton createBtn = new JButton("Tạo đơn hàng mới");
        createBtn.addActionListener(e -> showCreateOrderDialog());
        buttonPanel.add(createBtn);
        
        topPanel.add(filterPanel, BorderLayout.WEST);
        topPanel.add(buttonPanel, BorderLayout.EAST);
        
        String[] columns = {"ID", "Khách hàng", "SĐT", "Tổng tiền", 
                           "Trạng thái", "Ngày tạo"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        orderTable = new JTable(tableModel);
        orderTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        orderTable.setRowHeight(25);
        
        JScrollPane scrollPane = new JScrollPane(orderTable);
        
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        
        JButton viewBtn = new JButton("Xem chi tiết");
        viewBtn.addActionListener(e -> viewOrderDetail());
        
        JButton updateStatusBtn = new JButton("Cập nhật trạng thái");
        updateStatusBtn.addActionListener(e -> updateOrderStatus());
        
        bottomPanel.add(viewBtn);
        bottomPanel.add(updateStatusBtn);
        
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private void loadOrders() {
        try {
            List<Order> orders = orderDAO.findAll();
            displayOrders(orders);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Lỗi tải dữ liệu: " + e.getMessage());
        }
    }
    
    private void filterOrders() {
        String selectedStatus = (String) statusFilter.getSelectedItem();
        
        try {
            List<Order> orders;
            if ("Tất cả".equals(selectedStatus)) {
                orders = orderDAO.findAll();
            } else {
                String status = mapStatusToValue(selectedStatus);
                orders = orderDAO.findByStatus(status);
            }
            displayOrders(orders);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Lỗi lọc dữ liệu: " + e.getMessage());
        }
    }
    
    private void displayOrders(List<Order> orders) {
        tableModel.setRowCount(0);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        
        for (Order order : orders) {
            tableModel.addRow(new Object[]{
                order.getId(),
                order.getCustomerName(),
                order.getCustomerPhone(),
                String.format("%,d", order.getFinalAmount().longValue()),
                order.getStatusText(),
                order.getCreatedAt().format(formatter)
            });
        }
    }
    
    private void showCreateOrderDialog() {
        CreateOrderDialog dialog = new CreateOrderDialog(
            (Frame) SwingUtilities.getWindowAncestor(this), currentUser);
        dialog.setVisible(true);
        
        if (dialog.isSuccess()) {
            loadOrders();
        }
    }
    
    private void viewOrderDetail() {
        int row = orderTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn đơn hàng");
            return;
        }
        
        try {
            int orderId = (int) tableModel.getValueAt(row, 0);
            Order order = orderDAO.findById(orderId);
            
            if (order != null) {
                OrderDetailDialog dialog = new OrderDetailDialog(
                    (Frame) SwingUtilities.getWindowAncestor(this), order);
                dialog.setVisible(true);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + e.getMessage());
        }
    }
    
    private void updateOrderStatus() {
        int row = orderTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn đơn hàng");
            return;
        }
        
        try {
            int orderId = (int) tableModel.getValueAt(row, 0);
            Order order = orderDAO.findById(orderId);
            
            String[] statuses = {"Chờ xử lý", "Đã thanh toán", "Hoàn thành", "Đã hủy"};
            String selected = (String) JOptionPane.showInputDialog(this,
                "Chọn trạng thái mới:", "Cập nhật trạng thái",
                JOptionPane.QUESTION_MESSAGE, null, statuses, order.getStatusText());
            
            if (selected != null) {
                String newStatus = mapStatusToValue(selected);
                if (orderService.updateOrderStatus(orderId, newStatus)) {
                    JOptionPane.showMessageDialog(this, "Cập nhật thành công!");
                    loadOrders();
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + e.getMessage());
        }
    }
    
    private String mapStatusToValue(String displayText) {
        return switch (displayText) {
            case "Chờ xử lý" -> "PENDING";
            case "Đã thanh toán" -> "PAID";
            case "Hoàn thành" -> "COMPLETED";
            case "Đã hủy" -> "CANCELLED";
            default -> displayText;
        };
    }
}