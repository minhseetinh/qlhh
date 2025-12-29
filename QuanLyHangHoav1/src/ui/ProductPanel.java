package ui;

import dao.CategoryDAO;
import dao.ProductDAO;
import model.Category;
import model.Product;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.sql.SQLException;
import java.util.List;
import javax.imageio.ImageIO;

public class ProductPanel extends JPanel {
    private ProductDAO productDAO;
    private CategoryDAO categoryDAO;
    private JTable productTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    
    public ProductPanel() {
        productDAO = new ProductDAO();
        categoryDAO = new CategoryDAO();
        initComponents();
        loadProducts();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Tìm kiếm:"));
        searchField = new JTextField(20);
        searchPanel.add(searchField);
        JButton searchBtn = new JButton("Tìm");
        searchBtn.addActionListener(e -> searchProducts());
        searchPanel.add(searchBtn);
        JButton refreshBtn = new JButton("Làm mới");
        refreshBtn.addActionListener(e -> loadProducts());
        searchPanel.add(refreshBtn);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton addBtn = new JButton("Thêm sản phẩm");
        addBtn.addActionListener(e -> showAddDialog());
        buttonPanel.add(addBtn);
        
        topPanel.add(searchPanel, BorderLayout.WEST);
        topPanel.add(buttonPanel, BorderLayout.EAST);
        
        String[] columns = {"Ảnh", "ID", "Tên sản phẩm", "Mã SKU", "Giá bán", 
                           "Giá vốn", "Tồn kho", "Phân loại"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            
            @Override
            public Class<?> getColumnClass(int column) {
                // Cột đầu tiên là ImageIcon
                if (column == 0) {
                    return ImageIcon.class;
                }
                return Object.class;
            }
        };
        
        productTable = new JTable(tableModel);
        productTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        productTable.setRowHeight(60); // Tăng chiều cao hàng để hiển thị ảnh
        
        // Cột ảnh
        productTable.getColumnModel().getColumn(0).setPreferredWidth(70);
        productTable.getColumnModel().getColumn(0).setMaxWidth(70);
        
        // Các cột khác
        productTable.getColumnModel().getColumn(1).setPreferredWidth(50);
        productTable.getColumnModel().getColumn(2).setPreferredWidth(200);
        
        // Custom renderer để hiển thị ảnh đẹp hơn
        productTable.getColumnModel().getColumn(0).setCellRenderer(new ImageRenderer());
        
        // Row coloring cho tồn kho thấp
        productTable.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, 
                                                                 isSelected, hasFocus, row, column);
                
                // Bỏ qua cột ảnh
                if (column == 0) {
                    return c;
                }
                
                int quantity = Integer.parseInt(table.getValueAt(row, 6).toString());
                if (!isSelected) {
                    if (quantity < 50) {
                        c.setBackground(new Color(255, 200, 200));
                    } else {
                        c.setBackground(Color.WHITE);
                    }
                }
                return c;
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(productTable);
        
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        JButton editBtn = new JButton("Sửa");
        editBtn.addActionListener(e -> showEditDialog());
        JButton deleteBtn = new JButton("Xóa");
        deleteBtn.addActionListener(e -> deleteProduct());
        JButton viewImageBtn = new JButton("Xem ảnh lớn");
        viewImageBtn.addActionListener(e -> viewLargeImage());
        
        bottomPanel.add(editBtn);
        bottomPanel.add(deleteBtn);
        bottomPanel.add(viewImageBtn);
        
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    // Custom renderer cho cột ảnh
    class ImageRenderer extends JLabel implements TableCellRenderer {
        public ImageRenderer() {
            setHorizontalAlignment(JLabel.CENTER);
            setOpaque(true);
        }
        
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            
            if (value instanceof ImageIcon) {
                setIcon((ImageIcon) value);
                setText("");
            } else {
                setIcon(null);
                setText("No Image");
            }
            
            if (isSelected) {
                setBackground(table.getSelectionBackground());
            } else {
                setBackground(table.getBackground());
            }
            
            return this;
        }
    }
    
    private ImageIcon loadProductImage(String imagePath) {
        if (imagePath == null || imagePath.isEmpty()) {
            // Tạo ảnh placeholder
            return createPlaceholderIcon();
        }
        
        try {
            File imgFile = new File(imagePath);
            if (imgFile.exists()) {
                BufferedImage img = ImageIO.read(imgFile);
                if (img != null) {
                    // Scale ảnh về 50x50 cho table
                    Image scaledImg = img.getScaledInstance(50, 50, Image.SCALE_SMOOTH);
                    return new ImageIcon(scaledImg);
                }
            }
        } catch (Exception e) {
            System.err.println("Không thể load ảnh: " + e.getMessage());
        }
        
        return createPlaceholderIcon();
    }
    
    private ImageIcon createPlaceholderIcon() {
        BufferedImage placeholder = new BufferedImage(50, 50, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = placeholder.createGraphics();
        
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, 
                            RenderingHints.VALUE_ANTIALIAS_ON);
        
        GradientPaint gradient = new GradientPaint(
            0, 0, new Color(230, 230, 230),
            50, 50, new Color(200, 200, 200)
        );
        g2d.setPaint(gradient);
        g2d.fillRect(0, 0, 50, 50);
        
        g2d.setColor(new Color(150, 150, 150));
        g2d.drawRect(0, 0, 49, 49);
        
        g2d.setColor(Color.GRAY);
        g2d.fillRect(20, 15, 10, 8);
        g2d.fillOval(17, 20, 16, 16);
        
        g2d.dispose();
        return new ImageIcon(placeholder);
    }
    
    private void loadProducts() {
        try {
            List<Product> products = productDAO.findAll();
            tableModel.setRowCount(0);
            
            for (Product p : products) {
                // Load ảnh cho mỗi sản phẩm
                ImageIcon productImage = loadProductImage(p.getImagePath());
                
                tableModel.addRow(new Object[]{
                    productImage,              // Cột ảnh
                    p.getId(),
                    p.getName(),
                    p.getSku(),
                    String.format("%,.0f", p.getSellingPrice()),
                    String.format("%,.0f", p.getCostPrice()),
                    p.getQuantity(),
                    p.getCategoryName()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, 
                "Lỗi tải dữ liệu: " + e.getMessage(),
                "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void searchProducts() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            loadProducts();
            return;
        }
        
        try {
            List<Product> products = productDAO.search(keyword);
            tableModel.setRowCount(0);
            
            for (Product p : products) {
                ImageIcon productImage = loadProductImage(p.getImagePath());
                
                tableModel.addRow(new Object[]{
                    productImage,
                    p.getId(), 
                    p.getName(), 
                    p.getSku(),
                    String.format("%,.0f", p.getSellingPrice()),
                    String.format("%,.0f", p.getCostPrice()),
                    p.getQuantity(), 
                    p.getCategoryName()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, 
                "Lỗi tìm kiếm: " + e.getMessage(),
                "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void showAddDialog() {
        ProductDialog dialog = new ProductDialog((Frame) 
            SwingUtilities.getWindowAncestor(this), null);
        dialog.setVisible(true);
        
        if (dialog.isSuccess()) {
            loadProducts();
        }
    }
    
    private void showEditDialog() {
        int row = productTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, 
                "Vui lòng chọn sản phẩm cần sửa");
            return;
        }
        
        int productId = (int) tableModel.getValueAt(row, 1); // Cột ID là 1 (không phải 0)
        try {
            Product product = productDAO.findById(productId);
            ProductDialog dialog = new ProductDialog((Frame) 
                SwingUtilities.getWindowAncestor(this), product);
            dialog.setVisible(true);
            
            if (dialog.isSuccess()) {
                loadProducts();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, 
                "Lỗi: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void deleteProduct() {
        int row = productTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, 
                "Vui lòng chọn sản phẩm cần xóa");
            return;
        }
        
        int productId = (int) tableModel.getValueAt(row, 1);
        String productName = (String) tableModel.getValueAt(row, 2);
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "⚠️ CẢNH BÁO: Xóa sản phẩm '" + productName + "' sẽ:\n" +
            "- Xóa TẤT CẢ chi tiết đơn hàng có sản phẩm này\n" +
            "- Xóa TẤT CẢ lịch sử nhập hàng\n" +
            "- KHÔNG THỂ KHÔI PHỤC!\n\n" +
            "Bạn có CHẮC CHẮN muốn xóa?",
            "⚠️ Xác nhận xóa vĩnh viễn", 
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                if (productDAO.delete(productId)) {
                    JOptionPane.showMessageDialog(this, 
                        "✅ Đã xóa sản phẩm và tất cả dữ liệu liên quan!");
                    loadProducts();
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, 
                    "Lỗi xóa: " + e.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
    }
    
    private void viewLargeImage() {
        int row = productTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn sản phẩm");
            return;
        }
        
        try {
            int productId = (int) tableModel.getValueAt(row, 1);
            Product product = productDAO.findById(productId);
            
            if (product.getImagePath() == null || product.getImagePath().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Sản phẩm này chưa có ảnh");
                return;
            }
            
            File imgFile = new File(product.getImagePath());
            if (!imgFile.exists()) {
                JOptionPane.showMessageDialog(this, "Không tìm thấy file ảnh");
                return;
            }
            
            BufferedImage img = ImageIO.read(imgFile);
            if (img != null) {
                int maxWidth = 600;
                int maxHeight = 600;
                int imgWidth = img.getWidth();
                int imgHeight = img.getHeight();
                
                if (imgWidth > maxWidth || imgHeight > maxHeight) {
                    double scale = Math.min((double) maxWidth / imgWidth, 
                                          (double) maxHeight / imgHeight);
                    imgWidth = (int) (imgWidth * scale);
                    imgHeight = (int) (imgHeight * scale);
                }
                
                Image scaledImg = img.getScaledInstance(imgWidth, imgHeight, Image.SCALE_SMOOTH);
                ImageIcon icon = new ImageIcon(scaledImg);
                
                JLabel label = new JLabel(icon);
                label.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
                
                JOptionPane.showMessageDialog(this, label, 
                    "Ảnh sản phẩm: " + product.getName(),
                    JOptionPane.PLAIN_MESSAGE);
            }
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Lỗi hiển thị ảnh: " + e.getMessage());
        }
    }
}