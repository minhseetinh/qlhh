package ui;

import dao.ReportDAO;
import model.ReportData;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

public class ReportPanel extends JPanel {
    private ReportDAO reportDAO;
    private JComboBox<String> reportTypeCombo;
    private JTextField startDateField;
    private JTextField endDateField;
    private JTextArea summaryArea;
    private JTable detailTable;
    private DefaultTableModel tableModel;
    
    public ReportPanel() {
        reportDAO = new ReportDAO();
        initComponents();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JPanel filterPanel = new JPanel();
        filterPanel.setBorder(BorderFactory.createTitledBorder("Chọn báo cáo"));
        filterPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 5));
        
        reportTypeCombo = new JComboBox<>(new String[]{
            "Báo cáo tồn kho",
            "Báo cáo doanh thu",
            "Top sản phẩm bán chạy",
            "Sản phẩm tồn kho thấp"
        });
        
        LocalDate today = LocalDate.now();
        LocalDate firstDayOfMonth = today.withDayOfMonth(1);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        
        startDateField = new JTextField(firstDayOfMonth.format(formatter), 10);
        endDateField = new JTextField(today.format(formatter), 10);
        
        JButton generateBtn = new JButton("Tạo báo cáo");
        generateBtn.addActionListener(e -> generateReport());
        
        filterPanel.add(new JLabel("Loại báo cáo:"));
        filterPanel.add(reportTypeCombo);
        filterPanel.add(new JLabel("Từ ngày:"));
        filterPanel.add(startDateField);
        filterPanel.add(new JLabel("Đến ngày:"));
        filterPanel.add(endDateField);
        filterPanel.add(generateBtn);
        
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        splitPane.setResizeWeight(0.3);
        
        JPanel summaryPanel = new JPanel(new BorderLayout());
        summaryPanel.setBorder(BorderFactory.createTitledBorder("Tổng quan"));
        summaryArea = new JTextArea(5, 50);
        summaryArea.setEditable(false);
        summaryArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        summaryPanel.add(new JScrollPane(summaryArea), BorderLayout.CENTER);
        
        JPanel detailPanel = new JPanel(new BorderLayout());
        detailPanel.setBorder(BorderFactory.createTitledBorder("Chi tiết"));
        
        tableModel = new DefaultTableModel();
        detailTable = new JTable(tableModel);
        detailTable.setAutoCreateRowSorter(true);
        detailPanel.add(new JScrollPane(detailTable), BorderLayout.CENTER);
        
        splitPane.setTopComponent(summaryPanel);
        splitPane.setBottomComponent(detailPanel);
        
        add(filterPanel, BorderLayout.NORTH);
        add(splitPane, BorderLayout.CENTER);
        
        generateReport();
    }
    
    private void generateReport() {
        String reportType = (String) reportTypeCombo.getSelectedItem();
        String startDate = startDateField.getText();
        String endDate = endDateField.getText();
        
        try {
            switch (reportType) {
                case "Báo cáo tồn kho":
                    showInventoryReport();
                    break;
                case "Báo cáo doanh thu":
                    showRevenueReport(startDate, endDate);
                    break;
                case "Top sản phẩm bán chạy":
                    showTopSellingReport(startDate, endDate);
                    break;
                case "Sản phẩm tồn kho thấp":
                    showLowStockReport();
                    break;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Lỗi tạo báo cáo: " + e.getMessage(),
                "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void showInventoryReport() throws SQLException {
        ReportData data = reportDAO.getInventoryReport();
        
        StringBuilder summary = new StringBuilder();
        summary.append("=== BÁO CÁO TỒN KHO ===\n\n");
        summary.append(String.format("Tổng số sản phẩm: %d\n", 
            data.getMetadata().get("totalProducts")));
        summary.append(String.format("Tổng giá trị tồn kho: %s VNĐ\n", 
            formatMoney((BigDecimal) data.getMetadata().get("totalValue"))));
        summary.append(String.format("Sản phẩm tồn kho thấp: %d\n", 
            data.getMetadata().get("lowStockCount")));
        
        summaryArea.setText(summary.toString());
        
        tableModel.setColumnIdentifiers(new String[]{
            "ID", "Tên sản phẩm", "SKU", "Tồn kho", 
            "Giá bán", "Giá trị", "Trạng thái"
        });
        tableModel.setRowCount(0);
        
        for (Map<String, Object> row : data.getDetails()) {
            int quantity = ((Number) row.get("quantity")).intValue();
            String status = quantity < 50 ? "⚠ Thấp" : "✓ Ổn định";
            
            tableModel.addRow(new Object[]{
                row.get("id"),
                row.get("name"),
                row.get("sku"),
                quantity,
                formatMoney((BigDecimal) row.get("selling_price")),
                formatMoney((BigDecimal) row.get("total_value")),
                status
            });
        }
    }
    
    private void showRevenueReport(String startDate, String endDate) throws SQLException {
        ReportData data = reportDAO.getRevenueReport(startDate, endDate);
        
        StringBuilder summary = new StringBuilder();
        summary.append("=== BÁO CÁO DOANH THU & LỢI NHUẬN ===\n\n");
        summary.append(String.format("Khoảng thời gian: %s đến %s\n\n", startDate, endDate));
        summary.append(String.format("Tổng doanh thu: %s VNĐ\n", 
            formatMoney((BigDecimal) data.getMetadata().get("totalRevenue"))));
        summary.append(String.format("Tổng giá vốn: %s VNĐ\n", 
            formatMoney((BigDecimal) data.getMetadata().get("totalCost"))));
        summary.append(String.format("Tổng lợi nhuận: %s VNĐ\n", 
            formatMoney((BigDecimal) data.getMetadata().get("totalProfit"))));
        summary.append(String.format("Số đơn hàng: %d\n", 
            data.getMetadata().get("orderCount")));
        
        BigDecimal revenue = (BigDecimal) data.getMetadata().get("totalRevenue");
        BigDecimal cost = (BigDecimal) data.getMetadata().get("totalCost");
        if (revenue.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal margin = cost.divide(revenue, 4, BigDecimal.ROUND_HALF_UP)
                                   .multiply(BigDecimal.valueOf(100));
            summary.append(String.format("Tỷ suất lợi nhuận: %.2f%%\n", 
                100 - margin.doubleValue()));
        }
        
        summaryArea.setText(summary.toString());
        
        tableModel.setColumnIdentifiers(new String[]{
            "Ngày", "Số đơn", "Doanh thu", "Giá vốn", "Lợi nhuận"
        });
        tableModel.setRowCount(0);
        
        for (Map<String, Object> row : data.getDetails()) {
            BigDecimal rev = (BigDecimal) row.get("revenue");
            BigDecimal cst = (BigDecimal) row.get("cost");
            BigDecimal profit = rev.subtract(cst);
            
            tableModel.addRow(new Object[]{
                row.get("date"),
                row.get("order_count"),
                formatMoney(rev),
                formatMoney(cst),
                formatMoney(profit)
            });
        }
    }
    
    private void showTopSellingReport(String startDate, String endDate) throws SQLException {
        ReportData data = reportDAO.getTopSellingProducts(startDate, endDate, 5);
        
        StringBuilder summary = new StringBuilder();
        summary.append("=== TOP 5 SẢN PHẨM BÁN CHẠY ===\n\n");
        summary.append(String.format("Khoảng thời gian: %s đến %s\n", startDate, endDate));
        
        summaryArea.setText(summary.toString());
        
        tableModel.setColumnIdentifiers(new String[]{
            "Xếp hạng", "Sản phẩm", "Đã bán", "Doanh thu", "Lợi nhuận"
        });
        tableModel.setRowCount(0);
        
        int rank = 1;
        for (Map<String, Object> row : data.getDetails()) {
            BigDecimal rev = (BigDecimal) row.get("revenue");
            BigDecimal profit = (BigDecimal) row.get("profit");
            
            tableModel.addRow(new Object[]{
                rank++,
                row.get("product_name"),
                row.get("total_sold"),
                formatMoney(rev),
                formatMoney(profit)
            });
        }
    }
    
    private void showLowStockReport() throws SQLException {
        ReportData data = reportDAO.getLowStockProducts();
        
        StringBuilder summary = new StringBuilder();
        summary.append("=== SẢN PHẨM TỒN KHO THẤP ===\n\n");
        summary.append(String.format("Số lượng sản phẩm cần nhập thêm: %d\n", 
            data.getDetails().size()));
        summary.append("Mức cảnh báo: < 50 sản phẩm\n");
        
        summaryArea.setText(summary.toString());
        
        tableModel.setColumnIdentifiers(new String[]{
            "Mã SKU", "Tên sản phẩm", "Tồn kho hiện tại", "Phân loại"
        });
        tableModel.setRowCount(0);
        
        for (Map<String, Object> row : data.getDetails()) {
            tableModel.addRow(new Object[]{
                row.get("sku"),
                row.get("name"),
                row.get("quantity"),
                row.get("category_name")
            });
        }
    }
    
    private String formatMoney(BigDecimal amount) {
        if (amount == null) return "0";
        return String.format("%,d", amount.longValue());
    }
}