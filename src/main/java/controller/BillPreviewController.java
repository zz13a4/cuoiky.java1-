package controller;

import entity.Bill;
import entity.BillDetail;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;

public class BillPreviewController {
    
    @FXML private Label lblBillCode;
    @FXML private Label lblTable;
    @FXML private Label lblStaff;
    @FXML private Label lblDate;
    @FXML private Label lblCustomer;
    @FXML private Label lblPhone;
    @FXML private Label lblSubtotal;
    @FXML private Label lblDiscount;
    @FXML private Label lblTotal;
    @FXML private Label lblPaymentMethod;
    @FXML private Label lblPromoCode;
    @FXML private TextArea txtNote;
    
    @FXML private TableView<BillDetailItem> detailTable;
    @FXML private TableColumn<BillDetailItem, Integer> colStt;
    @FXML private TableColumn<BillDetailItem, String> colProductName;
    @FXML private TableColumn<BillDetailItem, Integer> colQuantity;
    @FXML private TableColumn<BillDetailItem, Double> colPrice;
    @FXML private TableColumn<BillDetailItem, Double> colTotal;
    
    @FXML private VBox discountBox;
    @FXML private VBox promoBox;
    @FXML private VBox noteBox;
    @FXML private HBox phoneBox;
    
    private Bill bill;
    private Stage stage;
    private SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
    
    public static class BillDetailItem {
        private int stt;
        private String productName;
        private int quantity;
        private double price;
        private double total;
        
        public BillDetailItem(int stt, String productName, int quantity, double price, double total) {
            this.stt = stt;
            this.productName = productName;
            this.quantity = quantity;
            this.price = price;
            this.total = total;
        }
        
        public int getStt() { return stt; }
        public String getProductName() { return productName; }
        public int getQuantity() { return quantity; }
        public double getPrice() { return price; }
        public double getTotal() { return total; }
    }
    
    @FXML
    private void initialize() {
        setupTable();
    }
    
    private void setupTable() {
        colStt.setCellValueFactory(new PropertyValueFactory<>("stt"));
        colProductName.setCellValueFactory(new PropertyValueFactory<>("productName"));
        colQuantity.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("total"));
        
        colPrice.setCellFactory(column -> new TableCell<BillDetailItem, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format("%,.0fđ", item));
                }
            }
        });
        
        colTotal.setCellFactory(column -> new TableCell<BillDetailItem, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format("%,.0fđ", item));
                }
            }
        });
    }
    
    public void setBill(Bill bill) {
        this.bill = bill;
        displayBillInfo();
    }
    
    public void setStage(Stage stage) {
        this.stage = stage;
    }
    
    private void displayBillInfo() {
        if (bill == null) return;
        
        lblBillCode.setText(bill.getBillCode());
        lblTable.setText("Bàn " + bill.getTable().getTableNumber());
        lblStaff.setText(bill.getUser().getFullName());
        lblDate.setText(sdf.format(bill.getCreatedAt()));
        
        String customerName = bill.getCustomerName() != null && !bill.getCustomerName().isEmpty() 
                ? bill.getCustomerName() : "Khách lẻ";
        lblCustomer.setText(customerName);
        
        if (bill.getCustomerPhone() != null && !bill.getCustomerPhone().isEmpty()) {
            lblPhone.setText(bill.getCustomerPhone());
            phoneBox.setVisible(true);
        }
        
        lblSubtotal.setText(String.format("%,.0fđ", bill.getSubtotal()));
        
        if (bill.getDiscountAmount() > 0) {
            lblDiscount.setText(String.format("%,.0fđ", bill.getDiscountAmount()));
            discountBox.setVisible(true);
        }
        
        if (bill.getPromotion() != null) {
            lblPromoCode.setText(bill.getPromotion().getCode() + " - " + bill.getPromotion().getName());
            promoBox.setVisible(true);
        }
        
        lblTotal.setText(String.format("%,.0fđ", bill.getTotalAmount()));
        lblPaymentMethod.setText(bill.getPaymentMethodText());
        
        if (bill.getNote() != null && !bill.getNote().isEmpty()) {
            txtNote.setText(bill.getNote());
            noteBox.setVisible(true);
        }
        
        ObservableList<BillDetailItem> items = FXCollections.observableArrayList();
        int stt = 1;
        if (bill.getDetails() != null) {
            for (BillDetail detail : bill.getDetails()) {
                items.add(new BillDetailItem(
                    stt++,
                    detail.getProduct().getName(),
                    detail.getQuantity(),
                    detail.getPrice(),
                    detail.getPrice() * detail.getQuantity()
                ));
            }
        }
        detailTable.setItems(items);
    }
    
    @FXML
    private void handlePrint() {
        String billContent = generateBillText();
        
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("In hóa đơn");
        alert.setHeaderText("Nội dung hóa đơn");
        
        TextArea textArea = new TextArea(billContent);
        textArea.setEditable(false);
        textArea.setPrefWidth(500);
        textArea.setPrefHeight(400);
        textArea.setStyle("-fx-font-family: monospace;");
        
        alert.getDialogPane().setContent(textArea);
        alert.showAndWait();
    }
    
    @FXML
    private void handleSavePDF() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Lưu hóa đơn");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Text Files", "*.txt")
        );
        fileChooser.setInitialFileName("Hoa_don_" + bill.getBillCode() + ".txt");
        
        File file = fileChooser.showSaveDialog(stage);
        if (file != null) {
            try (PrintWriter printWriter = new PrintWriter(new FileWriter(file))) {
                printWriter.println(generateBillText());
                
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Thành công");
                alert.setHeaderText("Lưu hóa đơn thành công!");
                alert.setContentText("Hóa đơn đã được lưu tại:\n" + file.getAbsolutePath());
                alert.showAndWait();
                
            } catch (Exception e) {
                e.printStackTrace();
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Lỗi");
                alert.setHeaderText("Lưu hóa đơn thất bại!");
                alert.setContentText("Chi tiết: " + e.getMessage());
                alert.showAndWait();
            }
        }
    }
    
    @FXML
    private void handleCopy() {
        String billContent = generateBillText();
        
        javafx.scene.input.Clipboard clipboard = javafx.scene.input.Clipboard.getSystemClipboard();
        javafx.scene.input.ClipboardContent content = new javafx.scene.input.ClipboardContent();
        content.putString(billContent);
        clipboard.setContent(content);
        
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Thành công");
        alert.setHeaderText("Đã sao chép!");
        alert.setContentText("Nội dung hóa đơn đã được sao chép vào bộ nhớ tạm.");
        alert.showAndWait();
    }
    
    @FXML
    private void handleClose() {
        if (stage != null) {
            stage.close();
        }
    }
    
    private String generateBillText() {
        StringBuilder sb = new StringBuilder();
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        
        sb.append("\n");
        sb.append("          QUÁN CAFE          \n");
        sb.append("==============================\n");
        sb.append("Mã HD: ").append(bill.getBillCode()).append("\n");
        sb.append("Bàn: ").append(bill.getTable().getTableNumber()).append("\n");
        sb.append("Ngày: ").append(sdf.format(bill.getCreatedAt())).append("\n");
        sb.append("NV: ").append(bill.getUser().getFullName()).append("\n");
        if (bill.getCustomerName() != null && !bill.getCustomerName().isEmpty()) {
            sb.append("KH: ").append(bill.getCustomerName()).append("\n");
        }
        sb.append("------------------------------\n");
        sb.append(String.format("%-30s %3s %12s\n", "Sản phẩm", "SL", "Thành tiền"));
        sb.append("------------------------------\n");
        
        if (bill.getDetails() != null) {
            for (BillDetail detail : bill.getDetails()) {
                String name = detail.getProduct().getName();
                sb.append(String.format("%-30s %3d %12.0f\n", 
                    name, detail.getQuantity(), detail.getPrice() * detail.getQuantity()));
            }
        }
        
        sb.append("------------------------------\n");
        sb.append(String.format("%-30s %12.0f\n", "Tạm tính:", bill.getSubtotal()));
        if (bill.getDiscountAmount() > 0) {
            sb.append(String.format("%-30s %12.0f\n", "Giảm giá:", bill.getDiscountAmount()));
        }
        sb.append(String.format("%-30s %12.0f\n", "Tổng cộng:", bill.getTotalAmount()));
        sb.append("------------------------------\n");
        sb.append("PTTT: ").append(bill.getPaymentMethodText()).append("\n");
        sb.append("==============================\n");
        sb.append("      CẢM ƠN QUÝ KHÁCH!      \n");
        sb.append("\n");
        
        return sb.toString();
    }
}