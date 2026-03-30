package controller;

import dao.BillDAO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import service.ExcelService;
import service.ReportService;
import util.DateUtil;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.Map;

public class StatisticsController {
    
    @FXML private DatePicker dpStartDate;
    @FXML private DatePicker dpEndDate;
    @FXML private Label lblTotalRevenue;
    @FXML private Label lblTotalBills;
    @FXML private Label lblAverageBill;
    
    @FXML private BarChart<String, Number> revenueChart;
    @FXML private CategoryAxis xAxis;
    @FXML private NumberAxis yAxis;
    
    @FXML private TableView<Object[]> topProductTable;
    @FXML private TableColumn<Object[], String> colProductName;
    @FXML private TableColumn<Object[], Long> colQuantity;
    @FXML private TableColumn<Object[], Double> colRevenue;
    
    @FXML private PieChart categoryChart;
    
    private ReportService reportService = new ReportService();
    private ExcelService excelService = new ExcelService();
    private BillDAO billDAO = new BillDAO();
    
    @FXML
    private void initialize() {
        try {
            System.out.println("=== KHỞI TẠO STATISTICS CONTROLLER ===");
            setupDatePickers();
            setupTopProductTable();
            
            // Set default date range (this month)
            LocalDate now = LocalDate.now();
            dpStartDate.setValue(now.withDayOfMonth(1));
            dpEndDate.setValue(now);
            
            loadStatistics();
            System.out.println("=== KHỞI TẠO THÀNH CÔNG ===");
        } catch (Exception e) {
            System.err.println("Lỗi khởi tạo: " + e.getMessage());
            e.printStackTrace();
            showAlert("Lỗi", "Khởi tạo thất bại: " + e.getMessage());
        }
    }
    
    private void setupDatePickers() {
        dpStartDate.setValue(LocalDate.now().minusDays(30));
        dpEndDate.setValue(LocalDate.now());
    }
    
    private void setupTopProductTable() {
        colProductName.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty((String) cellData.getValue()[0]));
        colQuantity.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleLongProperty(((Number) cellData.getValue()[1]).longValue()).asObject());
        colRevenue.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleDoubleProperty(((Number) cellData.getValue()[2]).doubleValue()).asObject());
    }
    
    @FXML
    private void handleView() {
        loadStatistics();
    }
    
    @FXML
    private void handleExport() {
        try {
            Date startDate = Date.from(dpStartDate.getValue().atStartOfDay(ZoneId.systemDefault()).toInstant());
            Date endDate = Date.from(dpEndDate.getValue().atStartOfDay(ZoneId.systemDefault()).toInstant());
            endDate = DateUtil.atEndOfDay(endDate);
            
            Map<String, Object> report = reportService.getRevenueReport(startDate, endDate);
            
            TextInputDialog dialog = new TextInputDialog("bao_cao_doanh_thu.xlsx");
            dialog.setTitle("Xuất báo cáo");
            dialog.setHeaderText("Nhập tên file");
            dialog.setContentText("Tên file:");
            
            dialog.showAndWait().ifPresent(fileName -> {
                try {
                    excelService.exportRevenueReport(report, fileName);
                    showAlert("Thông báo", "Xuất báo cáo thành công: " + fileName);
                } catch (Exception e) {
                    showAlert("Lỗi", "Không thể xuất báo cáo: " + e.getMessage());
                }
            });
            
        } catch (Exception e) {
            showAlert("Lỗi", "Có lỗi xảy ra: " + e.getMessage());
        }
    }
    
    private void loadStatistics() {
        try {
            Date startDate = Date.from(dpStartDate.getValue().atStartOfDay(ZoneId.systemDefault()).toInstant());
            Date endDate = Date.from(dpEndDate.getValue().atStartOfDay(ZoneId.systemDefault()).toInstant());
            endDate = DateUtil.atEndOfDay(endDate);
            
            System.out.println("=== BẮT ĐẦU THỐNG KÊ ===");
            System.out.println("Start date: " + startDate);
            System.out.println("End date: " + endDate);
            
            // Kiểm tra dữ liệu trực tiếp từ database
            List<Object[]> testData = billDAO.getDailyRevenue(startDate, endDate);
            System.out.println("Dữ liệu thử nghiệm: " + testData.size() + " ngày");
            
            Map<String, Object> report = reportService.getRevenueReport(startDate, endDate);
            
            // Update summary labels
            lblTotalRevenue.setText(String.format("%,.0fđ", (Double) report.get("totalRevenue")));
            lblTotalBills.setText(String.valueOf((Long) report.get("totalBills")));
            lblAverageBill.setText(String.format("%,.0fđ", (Double) report.get("averageBill")));
            
            // Update top products table
            List<Object[]> topProductsList = (List<Object[]>) report.get("topProducts");
            if (topProductsList != null && !topProductsList.isEmpty()) {
                ObservableList<Object[]> topProducts = FXCollections.observableArrayList(topProductsList);
                topProductTable.setItems(topProducts);
                System.out.println("Top sản phẩm: " + topProductsList.size());
            } else {
                System.out.println("Không có dữ liệu top sản phẩm");
                topProductTable.setItems(FXCollections.observableArrayList());
            }
            
            // Update charts
            updateRevenueChart(startDate, endDate);
            updateCategoryChart(startDate, endDate);
            
            System.out.println("=== THỐNG KÊ THÀNH CÔNG ===");
            
        } catch (Exception e) {
            System.err.println("!!! LỖI CHI TIẾT KHI THỐNG KÊ !!!");
            e.printStackTrace();
            showAlert("Lỗi", "Không thể tải dữ liệu thống kê!\n\nChi tiết:\n" + e.getMessage());
        }
    }
    
    private void updateRevenueChart(Date startDate, Date endDate) {
        try {
            revenueChart.getData().clear();
            
            List<Object[]> dailyRevenue = billDAO.getDailyRevenue(startDate, endDate);
            
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName("Doanh thu");
            
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM");
            
            if (dailyRevenue != null && !dailyRevenue.isEmpty()) {
                for (Object[] row : dailyRevenue) {
                    try {
                        java.sql.Date sqlDate = (java.sql.Date) row[0];
                        LocalDate localDate = sqlDate.toLocalDate();
                        String dateStr = localDate.format(formatter);
                        double revenue = ((Number) row[1]).doubleValue();
                        
                        series.getData().add(new XYChart.Data<>(dateStr, revenue));
                        System.out.println("Thêm dữ liệu biểu đồ: " + dateStr + " = " + revenue);
                    } catch (Exception e) {
                        System.err.println("Lỗi xử lý dòng dữ liệu: " + e.getMessage());
                    }
                }
            } else {
                System.out.println("Không có dữ liệu doanh thu theo ngày");
                series.getData().add(new XYChart.Data<>("Không có dữ liệu", 0));
            }
            
            revenueChart.getData().add(series);
            xAxis.setLabel("Ngày");
            yAxis.setLabel("Doanh thu (VNĐ)");
            
        } catch (Exception e) {
            System.err.println("Lỗi updateRevenueChart: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void updateCategoryChart(Date startDate, Date endDate) {
        try {
            categoryChart.getData().clear();
            
            List<Object[]> categoryRevenue = billDAO.getRevenueByCategory(startDate, endDate);
            
            if (categoryRevenue != null && !categoryRevenue.isEmpty()) {
                ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();
                
                for (Object[] row : categoryRevenue) {
                    try {
                        String categoryName = (String) row[0];
                        double revenue = ((Number) row[1]).doubleValue();
                        
                        if (revenue > 0) {
                            pieData.add(new PieChart.Data(categoryName, revenue));
                            System.out.println("Thêm danh mục biểu đồ: " + categoryName + " = " + revenue);
                        }
                    } catch (Exception e) {
                        System.err.println("Lỗi xử lý danh mục: " + e.getMessage());
                    }
                }
                
                categoryChart.setData(pieData);
                categoryChart.setTitle("Doanh thu theo danh mục");
                categoryChart.setLabelsVisible(true);
            } else {
                System.out.println("Không có dữ liệu doanh thu theo danh mục");
                categoryChart.setTitle("Không có dữ liệu");
            }
            
        } catch (Exception e) {
            System.err.println("Lỗi updateCategoryChart: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}