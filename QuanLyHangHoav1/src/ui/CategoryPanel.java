package ui;

import dao.CategoryDAO;
import model.Category;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class CategoryPanel extends JPanel {
    private CategoryDAO categoryDAO;
    private JTable categoryTable;
    private DefaultTableModel tableModel;
    
    public CategoryPanel() {
        categoryDAO = new CategoryDAO();
        initComponents();
        loadCategories();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton addBtn = new JButton("Thêm phân loại");
        addBtn.addActionListener(e -> showAddDialog());
        topPanel.add(addBtn);
        
        String[] columns = {"ID", "Tên phân loại", "Mô tả"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        categoryTable = new JTable(tableModel);
        categoryTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        categoryTable.setRowHeight(25);
        categoryTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        
        JScrollPane scrollPane = new JScrollPane(categoryTable);
        
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        JButton editBtn = new JButton("Sửa");
        editBtn.addActionListener(e -> showEditDialog());
        JButton deleteBtn = new JButton("Xóa");
        deleteBtn.addActionListener(e -> deleteCategory());
        
        bottomPanel.add(editBtn);
        bottomPanel.add(deleteBtn);
        
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private void loadCategories() {
        try {
            List<Category> categories = categoryDAO.findAll();
            tableModel.setRowCount(0);
            
            for (Category c : categories) {
                tableModel.addRow(new Object[]{
                    c.getId(), c.getName(), c.getDescription()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Lỗi tải dữ liệu: " + e.getMessage());
        }
    }
    
    private void showAddDialog() {
        JTextField nameField = new JTextField(20);
        JTextArea descArea = new JTextArea(3, 20);
        
        JPanel panel = new JPanel(new GridLayout(2, 2, 5, 5));
        panel.add(new JLabel("Tên:"));
        panel.add(nameField);
        panel.add(new JLabel("Mô tả:"));
        panel.add(new JScrollPane(descArea));
        
        int result = JOptionPane.showConfirmDialog(this, panel,
            "Thêm phân loại", JOptionPane.OK_CANCEL_OPTION);
        
        if (result == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập tên");
                return;
            }
            
            try {
                Category category = new Category(name, descArea.getText().trim());
                if (categoryDAO.create(category)) {
                    JOptionPane.showMessageDialog(this, "Thêm thành công!");
                    loadCategories();
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Lỗi: " + e.getMessage());
            }
        }
    }
    
    private void showEditDialog() {
        int row = categoryTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn phân loại");
            return;
        }
        
        try {
            int id = (int) tableModel.getValueAt(row, 0);
            Category category = categoryDAO.findById(id);
            
            JTextField nameField = new JTextField(category.getName(), 20);
            JTextArea descArea = new JTextArea(category.getDescription(), 3, 20);
            
            JPanel panel = new JPanel(new GridLayout(2, 2, 5, 5));
            panel.add(new JLabel("Tên:"));
            panel.add(nameField);
            panel.add(new JLabel("Mô tả:"));
            panel.add(new JScrollPane(descArea));
            
            int result = JOptionPane.showConfirmDialog(this, panel,
                "Sửa phân loại", JOptionPane.OK_CANCEL_OPTION);
            
            if (result == JOptionPane.OK_OPTION) {
                category.setName(nameField.getText().trim());
                category.setDescription(descArea.getText().trim());
                
                if (categoryDAO.update(category)) {
                    JOptionPane.showMessageDialog(this, "Cập nhật thành công!");
                    loadCategories();
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + e.getMessage());
        }
    }
    
    private void deleteCategory() {
        int row = categoryTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn phân loại");
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Bạn có chắc muốn xóa phân loại này?",
            "Xác nhận", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                int id = (int) tableModel.getValueAt(row, 0);
                if (categoryDAO.delete(id)) {
                    JOptionPane.showMessageDialog(this, "Xóa thành công!");
                    loadCategories();
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this,
                    "Lỗi: " + e.getMessage() + 
                    "\nKhông thể xóa phân loại đã có sản phẩm");
            }
        }
    }
}