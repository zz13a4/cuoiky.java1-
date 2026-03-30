package controller;

import dao.BillDAO;
import entity.Bill;
import entity.BillDetail;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import util.DateUtil;
import util.PrintUtil;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

public class HistoryController {
    
    @FXML private TableView<Bill> billTable;
    @FXML private TableColumn<Bill, String> colBillCode;
    @FXML private TableColumn<Bill, Integer> colTable;
    @FXML private TableColumn<Bill, String> colCustomer;
    @FXML private TableColumn<Bill, Double> colTotal;
    @FXML private TableColumn<Bill, String> colPaymentMethod;
    @FXML private TableColumn<Bill, String> colStatus;
    @FXML private TableColumn<Bill, Date> colDate;
    
    @FXML private TableView<BillDetail> detailTable;
    @FXML private TableColumn<BillDetail, String> colProductName;
    @FXML private TableColumn<BillDetail, Integer> colQuantity;
    @FXML private TableColumn<BillDetail, Double> colPrice;
    @FXML private TableColumn<BillDetail, Double> colSubtotal;
    
    @FXML private DatePicker dpStartDate;
    @FXML private DatePicker dpEndDate;
    @FXML private ComboBox<String> cbStatus;
    @FXML private TextField txtSearch;
    @FXML private Label lblBillInfo;
    
    private BillDAO billDAO = new BillDAO();
    private ObservableList<Bill> billList = FXCollections.observableArrayList();
    
    @FXML
    private void initialize() {
        setupTables();
        setupDatePickers();
        setupStatusCombo();
        loadBills();
    }
    
    private void setupTables() {
        // Bill table
        colBillCode.setCellValueFactory(new PropertyValueFactory<>("billCode"));
        colTable.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleIntegerProperty(
                cellData.getValue().getTable().getTableNumber()).asObject());
        colCustomer.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));
        colPaymentMethod.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getPaymentMethodText()));
        colStatus.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getStatusText()));
        colDate.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
        
        billTable.setItems(billList);
        
        billTable.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldVal, newVal) -> {
                if (newVal != null) {
                    showBillDetails(newVal);
                }
            });
        
        // Detail table
        colProductName.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getProduct().getName()));
        colQuantity.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        colSubtotal.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleDoubleProperty(
                cellData.getValue().getPrice() * cellData.getValue().getQuantity()).asObject());
    }
    
    private void setupDatePickers() {
        dpStartDate.setValue(LocalDate.now().minusDays(30));
        dpEndDate.setValue(LocalDate.now());
    }
    
    private void setupStatusCombo() {
        cbStatus.getItems().addAll("Tất cả", "Đã thanh toán", "Chờ thanh toán", "Đã hủy");
        cbStatus.setValue("Tất cả");
    }
    
    private void loadBills() {
        try {
            Date startDate = Date.from(dpStartDate.getValue().atStartOfDay(ZoneId.systemDefault()).toInstant());
            Date endDate = Date.from(dpEndDate.getValue().atStartOfDay(ZoneId.systemDefault()).toInstant());
            endDate = DateUtil.atEndOfDay(endDate);
            
            List<Bill> bills = billDAO.findByDateRange(startDate, endDate);
            
            // Filter by status
            String status = cbStatus.getValue();
            if (!"Tất cả".equals(status)) {
                Bill.BillStatus billStatus;
                if ("Đã thanh toán".equals(status)) {
                    billStatus = Bill.BillStatus.COMPLETED;
                } else if ("Chờ thanh toán".equals(status)) {
                    billStatus = Bill.BillStatus.PENDING;
                } else {
                    billStatus = Bill.BillStatus.CANCELLED;
                }
                bills.removeIf(b -> b.getStatus() != billStatus);
            }
            
            // Filter by search
            String keyword = txtSearch.getText().toLowerCase();
            if (!keyword.isEmpty()) {
                bills.removeIf(b -> 
                    !b.getBillCode().toLowerCase().contains(keyword) &&
                    (b.getCustomerName() == null || !b.getCustomerName().toLowerCase().contains(keyword)) &&
                    !String.valueOf(b.getTable().getTableNumber()).contains(keyword));
            }
            
            billList.setAll(bills);
            
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Lỗi", "Không thể tải dữ liệu!");
        }
    }
    
    private void showBillDetails(Bill bill) {
        // Kiểm tra null cho bill.getDetails()
        List<BillDetail> detailsList = bill.getDetails();
        if (detailsList == null) {
            detailsList = new ArrayList<>();
        }
        ObservableList<BillDetail> details = FXCollections.observableArrayList(detailsList);
        detailTable.setItems(details);
        
        lblBillInfo.setText(String.format(
            "Mã HD: %s | Bàn: %d | Khách: %s | Ngày: %s | Tổng: %,.0fđ | PTTT: %s | TT: %s",
            bill.getBillCode(),
            bill.getTable().getTableNumber(),
            bill.getCustomerName() != null ? bill.getCustomerName() : "Khách lẻ",
            DateUtil.formatDateTime(bill.getCreatedAt()),
            bill.getTotalAmount(),
            bill.getPaymentMethodText(),
            bill.getStatusText()
        ));
    }
    
    @FXML
    private void handleSearch() {
        loadBills();
    }
    
    @FXML
    private void handleRefresh() {
        txtSearch.clear();
        cbStatus.setValue("Tất cả");
        loadBills();
    }
    
    @FXML
    private void handleViewDetails() {
        Bill selected = billTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Lỗi", "Vui lòng chọn hóa đơn!");
            return;
        }
        showBillDetails(selected);
    }
    
    @FXML
    private void handlePrintBill() {
        Bill selected = billTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Lỗi", "Vui lòng chọn hóa đơn cần in!");
            return;
        }
        
        if (selected.getStatus() == Bill.BillStatus.COMPLETED) {
            PrintUtil.printBill(selected);
            showAlert("Thông báo", "Đã gửi lệnh in hóa đơn!");
        } else {
            showAlert("Lỗi", "Chỉ có thể in hóa đơn đã thanh toán!");
        }
    }
    
    @FXML
    private void handleCancelBill() {
        Bill selected = billTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Lỗi", "Vui lòng chọn hóa đơn!");
            return;
        }
        
        if (selected.getStatus() != Bill.BillStatus.PENDING) {
            showAlert("Lỗi", "Chỉ có thể hủy hóa đơn đang chờ thanh toán!");
            return;
        }
        
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Xác nhận");
        confirm.setHeaderText("Hủy hóa đơn");
        confirm.setContentText("Bạn có chắc muốn hủy hóa đơn " + selected.getBillCode() + "?");
        
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            selected.setStatus(Bill.BillStatus.CANCELLED);
            billDAO.update(selected);
            loadBills();
            showAlert("Thông báo", "Đã hủy hóa đơn!");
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