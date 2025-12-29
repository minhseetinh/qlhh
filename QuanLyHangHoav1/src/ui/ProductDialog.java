package ui;

import dao.CategoryDAO;
import dao.ProductDAO;
import model.Category;
import model.Product;
import util.ValidationUtil;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.sql.SQLException;
import java.util.List;
import javax.imageio.ImageIO;

public class ProductDialog extends JDialog {
    private ProductDAO productDAO;
    private CategoryDAO categoryDAO;
    private Product product;
    private boolean success = false;
    
    private JTextField nameField;
    private JTextField skuField;
    private JTextField sellingPriceField;
    private JTextField costPriceField;
    private JTextField quantityField;
    private JComboBox<Category> categoryCombo;
    private JLabel imageLabel;
    private JButton uploadImageBtn;
    private String selectedImagePath;
    
    public ProductDialog(Frame parent, Product product) {
        super(parent, product == null ? "Thêm sản phẩm" : "Sửa sản phẩm", true);
        this.product = product;
        this.productDAO = new ProductDAO();
        this.categoryDAO = new CategoryDAO();
        
        initComponents();
        loadCategories();
        
        if (product != null) {
            fillData();
        }
    }
    
    private void initComponents() {
        setSize(550, 500);
        setLocationRelativeTo(getParent());
        setResizable(false);
        
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        int row = 0;
        
        // Tên sản phẩm
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.3;
        formPanel.add(new JLabel("Tên sản phẩm: *"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        nameField = new JTextField(20);
        formPanel.add(nameField, gbc);
        
        // SKU
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.3;
        formPanel.add(new JLabel("Mã SKU: *"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        skuField = new JTextField(20);
        formPanel.add(skuField, gbc);
        
        // Phân loại
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Phân loại: *"), gbc);
        gbc.gridx = 1;
        categoryCombo = new JComboBox<>();
        formPanel.add(categoryCombo, gbc);
        
        // Giá bán
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Giá bán: *"), gbc);
        gbc.gridx = 1;
        sellingPriceField = new JTextField(20);
        formPanel.add(sellingPriceField, gbc);
        
        // Giá vốn
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Giá vốn: *"), gbc);
        gbc.gridx = 1;
        costPriceField = new JTextField(20);
        formPanel.add(costPriceField, gbc);
        
        // Số lượng
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Số lượng: *"), gbc);
        gbc.gridx = 1;
        quantityField = new JTextField(20);
        quantityField.setText("0");
        formPanel.add(quantityField, gbc);
        
        //UPLOAD ẢNH
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Hình ảnh:"), gbc);
        
        gbc.gridx = 1;
        JPanel imagePanel = new JPanel(new BorderLayout(5, 5));
        
        imageLabel = new JLabel("Chưa có ảnh", SwingConstants.CENTER);
        imageLabel.setPreferredSize(new Dimension(150, 150));
        imageLabel.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        
        uploadImageBtn = new JButton("Chọn ảnh");
        uploadImageBtn.addActionListener(e -> selectImage());
        
        imagePanel.add(imageLabel, BorderLayout.CENTER);
        imagePanel.add(uploadImageBtn, BorderLayout.SOUTH);
        
        formPanel.add(imagePanel, gbc);
        
        mainPanel.add(formPanel, BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        
        JButton saveBtn = new JButton("Lưu");
        saveBtn.setPreferredSize(new Dimension(100, 30));
        saveBtn.addActionListener(e -> save());
        
        JButton cancelBtn = new JButton("Hủy");
        cancelBtn.setPreferredSize(new Dimension(100, 30));
        cancelBtn.addActionListener(e -> dispose());
        
        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);
        
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private void selectImage() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new javax.swing.filechooser.FileFilter() {
            public boolean accept(File f) {
                if (f.isDirectory()) return true;
                String name = f.getName().toLowerCase();
                return name.endsWith(".jpg") || name.endsWith(".jpeg") || 
                       name.endsWith(".png") || name.endsWith(".gif");
            }
            public String getDescription() {
                return "Image Files (*.jpg, *.jpeg, *.png, *.gif)";
            }
        });
        
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            selectedImagePath = selectedFile.getAbsolutePath();
            
            try {
                BufferedImage img = ImageIO.read(selectedFile);
                if (img != null) {
                    Image scaledImg = img.getScaledInstance(150, 150, Image.SCALE_SMOOTH);
                    imageLabel.setIcon(new ImageIcon(scaledImg));
                    imageLabel.setText("");
                }
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Không thể đọc ảnh: " + e.getMessage());
            }
        }
    }
    
    private String saveImageToResources(String sourcePath) {
        if (sourcePath == null || sourcePath.isEmpty()) {
            return null;
        }
        
        try {
            File imagesDir = new File("resources/images");
            if (!imagesDir.exists()) {
                imagesDir.mkdirs();
            }
            
            File sourceFile = new File(sourcePath);
            String extension = sourcePath.substring(sourcePath.lastIndexOf("."));
            String newFileName = System.currentTimeMillis() + extension;
            
            File destFile = new File(imagesDir, newFileName);
            
            // Copy file
            Files.copy(sourceFile.toPath(), destFile.toPath(), 
                      StandardCopyOption.REPLACE_EXISTING);
            
            return "resources/images/" + newFileName;
            
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, 
                "Lỗi lưu ảnh: " + e.getMessage());
            return null;
        }
    }
    
    private void loadCategories() {
        try {
            List<Category> categories = categoryDAO.findAll();
            for (Category cat : categories) {
                categoryCombo.addItem(cat);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Lỗi tải danh mục: " + e.getMessage(),
                "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void fillData() {
        nameField.setText(product.getName());
        skuField.setText(product.getSku());
        sellingPriceField.setText(product.getSellingPrice().toString());
        costPriceField.setText(product.getCostPrice().toString());
        quantityField.setText(String.valueOf(product.getQuantity()));
        
        if (product.getImagePath() != null && !product.getImagePath().isEmpty()) {
            selectedImagePath = product.getImagePath();
            try {
                File imgFile = new File(product.getImagePath());
                if (imgFile.exists()) {
                    BufferedImage img = ImageIO.read(imgFile);
                    if (img != null) {
                        Image scaledImg = img.getScaledInstance(150, 150, Image.SCALE_SMOOTH);
                        imageLabel.setIcon(new ImageIcon(scaledImg));
                        imageLabel.setText("");
                    }
                }
            } catch (IOException e) {
                System.err.println("Không thể load ảnh: " + e.getMessage());
            }
        }
        
        for (int i = 0; i < categoryCombo.getItemCount(); i++) {
            if (categoryCombo.getItemAt(i).getId() == product.getCategoryId()) {
                categoryCombo.setSelectedIndex(i);
                break;
            }
        }
        
        skuField.setEnabled(false);
    }
    
    private void save() {
        String name = nameField.getText().trim();
        String sku = skuField.getText().trim();
        String sellingPriceStr = sellingPriceField.getText().trim();
        String costPriceStr = costPriceField.getText().trim();
        String quantityStr = quantityField.getText().trim();
        
        if (!ValidationUtil.isNotEmpty(name)) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập tên sản phẩm");
            nameField.requestFocus();
            return;
        }
        
        String skuError = ValidationUtil.getSKUError(sku);
        if (skuError != null) {
            JOptionPane.showMessageDialog(this, skuError);
            skuField.requestFocus();
            return;
        }
        
        if (categoryCombo.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn phân loại");
            return;
        }
        
        BigDecimal sellingPrice, costPrice;
        int quantity;
        
        try {
            sellingPrice = new BigDecimal(sellingPriceStr);
            String priceError = ValidationUtil.getPriceError(sellingPrice, "Giá bán");
            if (priceError != null) {
                JOptionPane.showMessageDialog(this, priceError);
                sellingPriceField.requestFocus();
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Giá bán không hợp lệ");
            sellingPriceField.requestFocus();
            return;
        }
        
        try {
            costPrice = new BigDecimal(costPriceStr);
            String priceError = ValidationUtil.getPriceError(costPrice, "Giá vốn");
            if (priceError != null) {
                JOptionPane.showMessageDialog(this, priceError);
                costPriceField.requestFocus();
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Giá vốn không hợp lệ");
            costPriceField.requestFocus();
            return;
        }
        
        try {
            quantity = Integer.parseInt(quantityStr);
            String quantityError = ValidationUtil.getQuantityError(quantity);
            if (quantityError != null) {
                JOptionPane.showMessageDialog(this, quantityError);
                quantityField.requestFocus();
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Số lượng không hợp lệ");
            quantityField.requestFocus();
            return;
        }
        
        String imagePath = saveImageToResources(selectedImagePath);
        
        try {
            Category selectedCategory = (Category) categoryCombo.getSelectedItem();
            
            if (product == null) {
                product = new Product(name, sku, sellingPrice, costPrice, 
                                     quantity, selectedCategory.getId());
                product.setImagePath(imagePath);
                
                if (productDAO.create(product)) {
                    success = true;
                    JOptionPane.showMessageDialog(this, "Thêm sản phẩm thành công!");
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Không thể thêm sản phẩm");
                }
            } else {
                product.setName(name);
                product.setSellingPrice(sellingPrice);
                product.setCostPrice(costPrice);
                product.setQuantity(quantity);
                product.setCategoryId(selectedCategory.getId());
                
                if (imagePath != null) {
                    product.setImagePath(imagePath);
                }
                
                if (productDAO.update(product)) {
                    success = true;
                    JOptionPane.showMessageDialog(this, "Cập nhật sản phẩm thành công!");
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Không thể cập nhật sản phẩm");
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Lỗi: " + e.getMessage(),
                "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    public boolean isSuccess() {
        return success;
    }
}