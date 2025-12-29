package ui;

import dao.CustomerDAO;
import model.Customer;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class CustomerPanel extends JPanel {
    private CustomerDAO customerDAO;
    private JTable customerTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    
    public CustomerPanel() {
        customerDAO = new CustomerDAO();
        initComponents();
        loadCustomers();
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
        searchBtn.addActionListener(e -> searchCustomers());
        searchPanel.add(searchBtn);
        JButton refreshBtn = new JButton("Làm mới");
        refreshBtn.addActionListener(e -> loadCustomers());
        searchPanel.add(refreshBtn);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton addBtn = new JButton("Thêm khách hàng");
        addBtn.addActionListener(e -> showAddDialog());
        buttonPanel.add(addBtn);
        
        topPanel.add(searchPanel, BorderLayout.WEST);
        topPanel.add(buttonPanel, BorderLayout.EAST);
        
        String[] columns = {"ID", "Tên khách hàng", "Số điện thoại", "Địa chỉ"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        customerTable = new JTable(tableModel);
        customerTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        customerTable.setRowHeight(25);
        customerTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        
        JScrollPane scrollPane = new JScrollPane(customerTable);
        
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        JButton editBtn = new JButton("Sửa");
        editBtn.addActionListener(e -> showEditDialog());
        JButton deleteBtn = new JButton("Xóa");
        deleteBtn.addActionListener(e -> deleteCustomer());
        
        bottomPanel.add(editBtn);
        bottomPanel.add(deleteBtn);
        
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private void loadCustomers() {
        try {
            List<Customer> customers = customerDAO.findAll();
            tableModel.setRowCount(0);
            
            for (Customer c : customers) {
                tableModel.addRow(new Object[]{
                    c.getId(), c.getName(), c.getPhone(), c.getAddress()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Lỗi tải dữ liệu: " + e.getMessage());
        }
    }
    
    private void searchCustomers() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            loadCustomers();
            return;
        }
        
        try {
            List<Customer> customers = customerDAO.search(keyword);
            tableModel.setRowCount(0);
            
            for (Customer c : customers) {
                tableModel.addRow(new Object[]{
                    c.getId(), c.getName(), c.getPhone(), c.getAddress()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Lỗi tìm kiếm: " + e.getMessage());
        }
    }
    
    private void showAddDialog() {
        CustomerDialog dialog = new CustomerDialog(
            (Frame) SwingUtilities.getWindowAncestor(this), null);
        dialog.setVisible(true);
        
        if (dialog.isSuccess()) {
            loadCustomers();
        }
    }
    
    private void showEditDialog() {
        int row = customerTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn khách hàng");
            return;
        }
        
        try {
            int customerId = (int) tableModel.getValueAt(row, 0);
            Customer customer = customerDAO.findById(customerId);
            
            CustomerDialog dialog = new CustomerDialog(
                (Frame) SwingUtilities.getWindowAncestor(this), customer);
            dialog.setVisible(true);
            
            if (dialog.isSuccess()) {
                loadCustomers();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + e.getMessage());
        }
    }
    
    private void deleteCustomer() {
        int row = customerTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn khách hàng");
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Bạn có chắc muốn xóa khách hàng này?",
            "Xác nhận", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                int customerId = (int) tableModel.getValueAt(row, 0);
                if (customerDAO.delete(customerId)) {
                    JOptionPane.showMessageDialog(this, "Xóa thành công!");
                    loadCustomers();
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this,
                    "Lỗi xóa: " + e.getMessage());
            }
        }
    }
}