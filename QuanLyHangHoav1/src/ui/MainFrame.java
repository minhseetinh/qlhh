package ui;

import model.User;
import javax.swing.*;
import java.awt.*;


public class MainFrame extends JFrame {
    private User currentUser;
    private JPanel contentPanel;
    private CardLayout cardLayout;
    
    public MainFrame(User user) {
        this.currentUser = user;
        initComponents();
    }

    
    private void initComponents() {
        setTitle("Hệ Thống Quản Lý Hàng Hóa");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 700);
        setLocationRelativeTo(null);
        
        setJMenuBar(createMenuBar());
        
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        
        contentPanel.add(new DashboardPanel(), "dashboard");
        contentPanel.add(new ProductPanel(), "products");
        contentPanel.add(new CategoryPanel(), "categories");
        contentPanel.add(new OrderPanel(currentUser), "orders");
        contentPanel.add(new StockEntryPanel(currentUser), "stock");
        contentPanel.add(new CustomerPanel(), "customers");
        contentPanel.add(new ReportPanel(), "reports");
        
        add(contentPanel, BorderLayout.CENTER);
        
        JPanel statusBar = createStatusBar();
        add(statusBar, BorderLayout.SOUTH);
        
        cardLayout.show(contentPanel, "dashboard");
    }
    
    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.setOpaque(true);
        menuBar.setBackground(new Color(52, 73, 94));
        menuBar.setBorderPainted(false);
        
        JMenu homeMenu = new JMenu("🏠 Trang chủ"); 
        homeMenu.setForeground(Color.black);
        JMenuItem dashboardItem = new JMenuItem("🏠Dashboard");
        dashboardItem.addActionListener(e -> cardLayout.show(contentPanel, "dashboard"));
        homeMenu.add(dashboardItem);
        
        JMenu manageMenu = new JMenu("📋 Quản lý"); 
        manageMenu.setForeground(Color.black);
        
        JMenuItem productsItem = new JMenuItem("📦 Sản phẩm");
        productsItem.addActionListener(e -> cardLayout.show(contentPanel, "products"));
        manageMenu.add(productsItem);
        
        JMenuItem categoriesItem = new JMenuItem("🏷️ Phân loại");
        categoriesItem.addActionListener(e -> cardLayout.show(contentPanel, "categories"));
        manageMenu.add(categoriesItem);
        
        JMenuItem customersItem = new JMenuItem("👥 Khách hàng");
        customersItem.addActionListener(e -> cardLayout.show(contentPanel, "customers"));
        manageMenu.add(customersItem);
        
        JMenu transactionMenu = new JMenu("💰 Giao dịch");
        transactionMenu.setForeground(Color.black);
        
        JMenuItem ordersItem = new JMenuItem("🛒 Đơn hàng");
        ordersItem.addActionListener(e -> cardLayout.show(contentPanel, "orders"));
        transactionMenu.add(ordersItem);
        
        JMenuItem stockItem = new JMenuItem("📥 Nhập hàng");
        stockItem.addActionListener(e -> cardLayout.show(contentPanel, "stock"));
        transactionMenu.add(stockItem);
        
        JMenu reportMenu = new JMenu("📊 Báo cáo");
        reportMenu.setForeground(Color.black);
        JMenuItem reportsItem = new JMenuItem("📊Xem báo cáo");
        reportsItem.addActionListener(e -> cardLayout.show(contentPanel, "reports"));
        reportMenu.add(reportsItem);
        
        JMenu systemMenu = new JMenu("⚙️ Hệ thống"); 
        systemMenu.setForeground(Color.black);
        JMenuItem logoutItem = new JMenuItem("🚪 Đăng xuất");
        logoutItem.addActionListener(e -> logout());
        systemMenu.add(logoutItem);
        
        JMenuItem exitItem = new JMenuItem("❌ Thoát");
        exitItem.addActionListener(e -> System.exit(0));
        systemMenu.add(exitItem);
        
        menuBar.add(homeMenu);
        menuBar.add(manageMenu);
        menuBar.add(transactionMenu);
        menuBar.add(reportMenu);
        menuBar.add(systemMenu);
        
        return menuBar;
    }
    
    private JPanel createStatusBar() {
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBorder(BorderFactory.createEtchedBorder());
        statusBar.setPreferredSize(new Dimension(0, 25));
        
        JLabel userLabel = new JLabel("  Người dùng: " + currentUser.getFullName() + 
                                     " (" + currentUser.getRole() + ")  ");
        JLabel timeLabel = new JLabel(new java.util.Date().toString() + "  ");
        
        statusBar.add(userLabel, BorderLayout.WEST);
        statusBar.add(timeLabel, BorderLayout.EAST);
        
        Timer timer = new Timer(1000, e -> {
            timeLabel.setText(new java.util.Date().toString() + "  ");
        });
        timer.start();
        
        return statusBar;
    }
    
    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Bạn có chắc muốn đăng xuất?",
            "Xác nhận đăng xuất",
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
            new LoginFrame().setVisible(true);
        }
    }
    
    public void switchToPanel(String panelName) {
        cardLayout.show(contentPanel, panelName);
    }
}