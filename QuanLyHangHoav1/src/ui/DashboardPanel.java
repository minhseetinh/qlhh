package ui;

import dao.ProductDAO;
import dao.OrderDAO;
import dao.ReportDAO;
import model.Product;
import model.Order;
import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class DashboardPanel extends JPanel {
    private ProductDAO productDAO;
    private OrderDAO orderDAO;
    
    public DashboardPanel() {
        productDAO = new ProductDAO();
        orderDAO = new OrderDAO();
        initComponents();
        loadDashboardData();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        setBackground(new Color(236, 240, 241));
        
        // Title
        JLabel titleLabel = new JLabel("HỆ THỐNG QUẢN LÝ HÀNG HOÁ");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(44, 62, 80));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 20, 0));
        add(titleLabel, BorderLayout.NORTH);
        
        // Main content with stats cards
        JPanel mainPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        mainPanel.setOpaque(false);
        
        
        // Stats cards panel
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 15, 15));
        statsPanel.setOpaque(false);
        
        // Create stat cards
        statsPanel.add(createStatCard("Tổng sản phẩm", "0", 
            new Color(52, 152, 219)));
        statsPanel.add(createStatCard("Tồn kho thấp", "0", 
            new Color(231, 76, 60)));
        statsPanel.add(createStatCard("Đơn hàng hôm nay", "0", 
            new Color(46, 204, 113)));
        statsPanel.add(createStatCard("Doanh thu tháng", "0 VNĐ", 
            new Color(155, 89, 182)));
        
        // Quick actions panel
        JPanel actionsPanel = new JPanel(new GridLayout(2, 4, 15, 15));
        actionsPanel.setOpaque(false);
        actionsPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Color.GRAY, 1),
            "Thao tác nhanh",
            0, 0, new Font("Arial", Font.BOLD, 14)));
        
        actionsPanel.add(createActionButton("Thêm sản phẩm", 
            new Color(52, 152, 219)));
        actionsPanel.add(createActionButton("Tạo đơn hàng", 
            new Color(46, 204, 113)));
        actionsPanel.add(createActionButton("Nhập hàng", 
            new Color(241, 196, 15)));
        actionsPanel.add(createActionButton("Thêm khách hàng", 
            new Color(155, 89, 182)));
        actionsPanel.add(createActionButton("Xem báo cáo", 
            new Color(230, 126, 34)));
        actionsPanel.add(createActionButton("Danh sách sản phẩm", 
            new Color(26, 188, 156)));
        actionsPanel.add(createActionButton("Quản lý phân loại", 
            new Color(52, 73, 94)));
        actionsPanel.add(createActionButton("Làm mới dữ liệu", 
            new Color(149, 165, 166)));
        
        mainPanel.add(statsPanel);
        mainPanel.add(actionsPanel);
        
        add(mainPanel, BorderLayout.CENTER);
        
        // Footer
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footerPanel.setOpaque(false);
        JLabel footerLabel = new JLabel("Chương trình quản lý hàng hóa");
        footerLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        footerLabel.setForeground(Color.GRAY);
        footerPanel.add(footerLabel);
        add(footerPanel, BorderLayout.SOUTH);
    }
    
    private JPanel createStatCard(String title, String value, Color color) {
        JPanel card = new JPanel();
        card.setLayout(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color, 2),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new GridLayout(2, 1, 0, 10));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setForeground(color); 

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 26));
        valueLabel.setForeground(color);
        valueLabel.setName(title);

        textPanel.add(titleLabel);
        textPanel.add(valueLabel);

        card.add(textPanel, BorderLayout.CENTER);

        return card;
    }

    
    private JButton createActionButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Arial", Font.BOLD, 12));
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(color.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(color);
            }
        });
        
        btn.addActionListener(e -> {
            MainFrame mainFrame = (MainFrame) SwingUtilities.getWindowAncestor(this);
            
            if (text.contains("Thêm sản phẩm")) {
                mainFrame.switchToPanel("products");
            } else if (text.contains("Tạo đơn hàng")) {
                mainFrame.switchToPanel("orders");
            } else if (text.contains("Nhập hàng")) {
                mainFrame.switchToPanel("stock");
            } else if (text.contains("Thêm khách hàng")) {
                mainFrame.switchToPanel("customers");
            } else if (text.contains("Xem báo cáo")) {
                mainFrame.switchToPanel("reports");
            } else if (text.contains("Danh sách sản phẩm")) {
                mainFrame.switchToPanel("products");
            } else if (text.contains("Quản lý phân loại")) {
                mainFrame.switchToPanel("categories");
            } else if (text.contains("Làm mới")) {
                loadDashboardData();
                JOptionPane.showMessageDialog(this, "Đã làm mới dữ liệu!✅");
            }
        });
        
        return btn;
    }
    
    private void loadDashboardData() {
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            int totalProducts = 0;
            int lowStockCount = 0;
            int todayOrders = 0;
            BigDecimal monthRevenue = BigDecimal.ZERO;
            
            @Override
            protected Void doInBackground() throws Exception {
                try {
                    // Load products data
                    List<Product> products = productDAO.findAll();
                    totalProducts = products.size();
                    lowStockCount = (int) products.stream()
                        .filter(p -> p.isLowStock()).count();
                    
                    // Load today's orders
                    String today = LocalDate.now().toString();
                    List<Order> orders = orderDAO.findByDateRange(today, today);
                    todayOrders = orders.size();
                    
                    // Calculate month revenue
                    LocalDate firstDay = LocalDate.now().withDayOfMonth(1);
                    LocalDate lastDay = LocalDate.now();
                    List<Order> monthOrders = orderDAO.findByDateRange(
                        firstDay.toString(), lastDay.toString());
                    
                    for (Order order : monthOrders) {
                        if ("PAID".equals(order.getStatus()) || 
                            "COMPLETED".equals(order.getStatus())) {
                            monthRevenue = monthRevenue.add(order.getFinalAmount());
                        }
                    }
                    
                } catch (SQLException e) {
                    e.printStackTrace();
                }
                return null;
            }
            
            @Override
            protected void done() {
                updateStatCard("Tổng sản phẩm", String.valueOf(totalProducts));
                updateStatCard("Tồn kho thấp", String.valueOf(lowStockCount));
                updateStatCard("Đơn hàng hôm nay", String.valueOf(todayOrders));
                updateStatCard("Doanh thu tháng", 
                    String.format("%,d VNĐ", monthRevenue.longValue()));
            }
        };
        
        worker.execute();
    }
    
    private void updateStatCard(String cardTitle, String newValue) {
        Component[] components = getComponents();
        for (Component comp : components) {
            if (comp instanceof JPanel) {
                updateStatCardRecursive((JPanel) comp, cardTitle, newValue);
            }
        }
    }
    
    private void updateStatCardRecursive(JPanel panel, String cardTitle, String newValue) {
        for (Component comp : panel.getComponents()) {
            if (comp instanceof JLabel) {
                JLabel label = (JLabel) comp;
                if (cardTitle.equals(label.getName())) {
                    label.setText(newValue);
                    return;
                }
            } else if (comp instanceof JPanel) {
                updateStatCardRecursive((JPanel) comp, cardTitle, newValue);
            }
        }
    }
}