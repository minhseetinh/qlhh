package ui;

import dao.CustomerDAO;
import model.Customer;
import util.ValidationUtil;
import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class CustomerDialog extends JDialog {
    private CustomerDAO customerDAO;
    private Customer customer;
    private boolean success = false;
    
    private JTextField nameField;
    private JTextField phoneField;
    private JTextArea addressArea;
    
    public CustomerDialog(Frame parent, Customer customer) {
        super(parent, customer == null ? "Thêm khách hàng" : "Sửa khách hàng", true);
        this.customer = customer;
        this.customerDAO = new CustomerDAO();
        
        initComponents();
        
        if (customer != null) {
            fillData();
        }
    }
    
    private void initComponents() {
        setSize(400, 300);
        setLocationRelativeTo(getParent());
        setResizable(false);
        
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.3;
        formPanel.add(new JLabel("Tên khách hàng: *"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        nameField = new JTextField(20);
        formPanel.add(nameField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.3;
        formPanel.add(new JLabel("Số điện thoại: *"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        phoneField = new JTextField(20);
        formPanel.add(phoneField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.3;
        formPanel.add(new JLabel("Địa chỉ:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        addressArea = new JTextArea(3, 20);
        addressArea.setLineWrap(true);
        addressArea.setWrapStyleWord(true);
        formPanel.add(new JScrollPane(addressArea), gbc);
        
        mainPanel.add(formPanel, BorderLayout.CENTER);
        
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
    
    private void fillData() {
        nameField.setText(customer.getName());
        phoneField.setText(customer.getPhone());
        addressArea.setText(customer.getAddress());
    }
    
    private void save() {
        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String address = addressArea.getText().trim();
        
        if (!ValidationUtil.isNotEmpty(name)) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập tên khách hàng");
            nameField.requestFocus();
            return;
        }
        
        String phoneError = ValidationUtil.getPhoneError(phone);
        if (phoneError != null) {
            JOptionPane.showMessageDialog(this, phoneError);
            phoneField.requestFocus();
            return;
        }
        
        try {
            if (customer == null) {
                customer = new Customer(name, phone, address);
                
                if (customerDAO.create(customer)) {
                    success = true;
                    JOptionPane.showMessageDialog(this, "Thêm khách hàng thành công!");
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Không thể thêm khách hàng");
                }
            } else {
                customer.setName(name);
                customer.setPhone(phone);
                customer.setAddress(address);
                
                if (customerDAO.update(customer)) {
                    success = true;
                    JOptionPane.showMessageDialog(this, "Cập nhật khách hàng thành công!");
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Không thể cập nhật khách hàng");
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