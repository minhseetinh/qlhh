package ui;

import dao.ProductDAO;
import dao.StockEntryDAO;
import model.Product;
import model.StockEntry;
import model.User;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class StockEntryPanel extends JPanel {
    private StockEntryDAO stockEntryDAO;
    private ProductDAO productDAO;
    private User currentUser;
    private JTable entryTable;
    private DefaultTableModel tableModel;
    
    public StockEntryPanel(User user) {
        this.currentUser = user;
        this.stockEntryDAO = new StockEntryDAO();
        this.productDAO = new ProductDAO();
        initComponents();
        loadEntries();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton addBtn = new JButton("Nhập hàng mới");
        addBtn.addActionListener(e -> showAddDialog());
        JButton refreshBtn = new JButton("Làm mới");
        refreshBtn.addActionListener(e -> loadEntries());
        topPanel.add(addBtn);
        topPanel.add(refreshBtn);
        
        String[] columns = {"ID", "Sản phẩm", "Số lượng", "Giá vốn", 
                           "Tổng giá trị", "Người nhập", "Ngày nhập"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        entryTable = new JTable(tableModel);
        entryTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        entryTable.setRowHeight(25);
        entryTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        
        JScrollPane scrollPane = new JScrollPane(entryTable);
        
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private void loadEntries() {
        try {
            List<StockEntry> entries = stockEntryDAO.findAll();
            tableModel.setRowCount(0);
            
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            
            for (StockEntry entry : entries) {
                tableModel.addRow(new Object[]{
                    entry.getId(),
                    entry.getProductName(),
                    entry.getQuantity(),
                    String.format("%,d", entry.getCostPrice().longValue()),
                    String.format("%,d", entry.getTotalValue().longValue()),
                    entry.getCreatedByName(),
                    entry.getCreatedAt().format(formatter)
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Lỗi tải dữ liệu: " + e.getMessage());
        }
    }
    
    private void showAddDialog() {
        try {
            List<Product> products = productDAO.findAll();
            
            if (products.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "Chưa có sản phẩm nào. Vui lòng thêm sản phẩm trước!");
                return;
            }
            
            Product selectedProduct = (Product) JOptionPane.showInputDialog(
                this, "Chọn sản phẩm:", "Nhập hàng",
                JOptionPane.QUESTION_MESSAGE, null,
                products.toArray(), null);
            
            if (selectedProduct == null) return;
            
            String qtyStr = JOptionPane.showInputDialog(this,
                "Nhập số lượng:", "100");
            
            if (qtyStr == null) return;
            
            int quantity;
            try {
                quantity = Integer.parseInt(qtyStr);
                if (quantity <= 0) {
                    JOptionPane.showMessageDialog(this, "Số lượng phải > 0");
                    return;
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Số lượng không hợp lệ");
                return;
            }
            
            String priceStr = JOptionPane.showInputDialog(this,
                "Nhập giá vốn:",
                selectedProduct.getCostPrice().toString());
            
            if (priceStr == null) return;
            
            BigDecimal costPrice;
            try {
                costPrice = new BigDecimal(priceStr);
                if (costPrice.compareTo(BigDecimal.ZERO) <= 0) {
                    JOptionPane.showMessageDialog(this, "Giá vốn phải > 0");
                    return;
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Giá vốn không hợp lệ");
                return;
            }
            
            String note = JOptionPane.showInputDialog(this,
                "Ghi chú (tùy chọn):", "");
            
            StockEntry entry = new StockEntry(
                selectedProduct.getId(),
                quantity,
                costPrice,
                note,
                currentUser.getId()
            );
            
            if (stockEntryDAO.create(entry)) {
                productDAO.updateQuantity(selectedProduct.getId(), quantity);
                
                if (!costPrice.equals(selectedProduct.getCostPrice())) {
                    selectedProduct.setCostPrice(costPrice);
                    productDAO.update(selectedProduct);
                }
                
                JOptionPane.showMessageDialog(this,
                    "Nhập hàng thành công!\n" +
                    "Số lượng tồn mới: " + 
                    (selectedProduct.getQuantity() + quantity));
                
                loadEntries();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Lỗi: " + e.getMessage(),
                "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
}