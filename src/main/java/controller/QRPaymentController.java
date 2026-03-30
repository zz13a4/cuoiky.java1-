package controller;

import entity.Bill;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.util.Duration;
import service.BillService;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

public class QRPaymentController {
    
    @FXML private Label lblAmount;
    @FXML private Label lblBillCode;
    @FXML private Label lblTable;
    @FXML private Label lblCustomer;
    @FXML private ImageView qrImageView;
    @FXML private Label lblTimer;
    @FXML private Label lblStatus;
    @FXML private Button btnConfirm;
    @FXML private Button btnCancel;
    
    private Bill bill;
    private BillService billService;
    private Timeline timer;
    private int timeLeft = 300;
    private AtomicBoolean isPaid = new AtomicBoolean(false);
    private javafx.scene.control.Dialog<Void> parentDialog;
    private Runnable onPaymentSuccess;
    
    @FXML
    private void initialize() {
        System.out.println("QRPaymentController initialized");
    }
    
    public void setData(Bill bill, BillService billService) {
        this.bill = bill;
        this.billService = billService;
        
        // HIỂN THỊ THÔNG TIN
        double totalAmount = bill.getTotalAmount();
        lblAmount.setText(String.format("%,.0f VNĐ", totalAmount));
        lblBillCode.setText("Mã HD: " + bill.getBillCode());
        lblTable.setText("Bàn: " + bill.getTable().getTableNumber());
        lblCustomer.setText("Khách: " + (bill.getCustomerName() != null && !bill.getCustomerName().isEmpty() ? bill.getCustomerName() : "Khách lẻ"));
        
        System.out.println("=== QR PAYMENT CONTROLLER ===");
        System.out.println("Bill Code: " + bill.getBillCode());
        System.out.println("Total Amount: " + totalAmount);
        
        // HIỂN THỊ QR CODE TỪ FILE
        displayQRCodeFromFile();
        
        // BẮT ĐẦU ĐẾM NGƯỢC
        startTimer();
    }
    
    public void setParentDialog(javafx.scene.control.Dialog<Void> dialog) {
        this.parentDialog = dialog;
    }
    
    public void setOnPaymentSuccess(Runnable callback) {
        this.onPaymentSuccess = callback;
    }
    
    private void displayQRCodeFromFile() {
        try {
            // Đường dẫn đến ảnh QR code có sẵn
            String qrImagePath = "/images/products/maqr.jpg";
            
            System.out.println("Đang tìm ảnh tại: " + qrImagePath);
            
            // Tải ảnh từ resources
            java.io.InputStream inputStream = getClass().getResourceAsStream(qrImagePath);
            
            if (inputStream != null) {
                Image qrImage = new Image(inputStream);
                qrImageView.setImage(qrImage);
                System.out.println("✅ Đã tải QR code thành công");
                lblStatus.setText("✅ QR Code đã sẵn sàng, vui lòng quét mã");
                lblStatus.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
            } else {
                System.err.println("❌ Không tìm thấy ảnh tại: " + qrImagePath);
                lblStatus.setText("⚠️ Không tìm thấy mã QR, vui lòng liên hệ nhân viên");
                lblStatus.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                showPaymentInfo();
            }
            
        } catch (Exception e) {
            System.err.println("Lỗi tải QR code: " + e.getMessage());
            e.printStackTrace();
            lblStatus.setText("⚠️ Lỗi tải mã QR: " + e.getMessage());
            lblStatus.setStyle("-fx-text-fill: #e74c3c;");
            showPaymentInfo();
        }
    }
    
    private void showPaymentInfo() {
        // Hiển thị thông tin thanh toán thay vì QR
        qrImageView.setImage(null);
        qrImageView.setStyle("-fx-background-color: #f0f0f0; -fx-border-color: #ccc; -fx-border-radius: 10;");
        
        javafx.scene.layout.VBox infoBox = new javafx.scene.layout.VBox(10);
        infoBox.setAlignment(javafx.geometry.Pos.CENTER);
        
        Label titleLabel = new Label("THÔNG TIN THANH TOÁN");
        titleLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        Label amountLabel = new Label(String.format("Số tiền: %,.0f VNĐ", bill.getTotalAmount()));
        amountLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #e74c3c;");
        
        Label codeLabel = new Label("Mã HD: " + bill.getBillCode());
        codeLabel.setStyle("-fx-font-size: 12px;");
        
        Label instructionLabel = new Label("Vui lòng thanh toán tại quầy");
        instructionLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #3498db;");
        
        infoBox.getChildren().addAll(titleLabel, amountLabel, codeLabel, instructionLabel);
        
        // Thêm vào container
        javafx.scene.Parent parent = qrImageView.getParent();
        if (parent instanceof javafx.scene.layout.StackPane) {
            ((javafx.scene.layout.StackPane) parent).getChildren().add(infoBox);
        }
    }
    
    private void startTimer() {
        timer = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
            timeLeft--;
            int minutes = timeLeft / 60;
            int seconds = timeLeft % 60;
            lblTimer.setText(String.format("Thời gian còn lại: %02d:%02d", minutes, seconds));
            
            if (timeLeft <= 60) {
                lblTimer.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
            }
            
            if (timeLeft <= 0) {
                timer.stop();
                lblStatus.setText("⏰ Hết thời gian thanh toán!");
                lblStatus.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                btnConfirm.setDisable(true);
                btnConfirm.setText("HẾT HẠN");
                btnConfirm.setStyle("-fx-background-color: #95a5a6;");
                btnCancel.setText("ĐÓNG");
            }
        }));
        timer.setCycleCount(Animation.INDEFINITE);
        timer.play();
    }
    
    @FXML
    private void handleConfirm() {
        if (isPaid.get()) {
            return;
        }
        
        System.out.println("=== XÁC NHẬN THANH TOÁN ===");
        System.out.println("Số tiền: " + bill.getTotalAmount());
        
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
            javafx.scene.control.Alert.AlertType.CONFIRMATION
        );
        alert.setTitle("Xác nhận thanh toán");
        alert.setHeaderText("Xác nhận đã thanh toán");
        alert.setContentText("Khách hàng đã thanh toán " + 
                            String.format("%,.0f VNĐ", bill.getTotalAmount()) + "?");
        
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            processPayment();
        }
    }
    
    private void processPayment() {
        try {
            System.out.println("Đang xử lý thanh toán...");
            lblStatus.setText("🔄 Đang xác nhận...");
            btnConfirm.setDisable(true);
            btnCancel.setDisable(true);
            
            // Giả lập xử lý thanh toán
            Thread.sleep(1000);
            
            isPaid.set(true);
            lblStatus.setText("✅ THANH TOÁN THÀNH CÔNG!");
            lblStatus.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
            
            System.out.println("Thanh toán thành công!");
            
            // Đóng dialog và gọi callback sau 1.5 giây
            new Thread(() -> {
                try {
                    Thread.sleep(1500);
                    javafx.application.Platform.runLater(() -> {
                        if (onPaymentSuccess != null) {
                            onPaymentSuccess.run();
                        }
                        if (parentDialog != null) {
                            parentDialog.close();
                        }
                    });
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }).start();
            
        } catch (Exception e) {
            e.printStackTrace();
            lblStatus.setText("❌ Lỗi: " + e.getMessage());
            btnConfirm.setDisable(false);
            btnCancel.setDisable(false);
        }
    }
    
    @FXML
    private void handleCancel() {
        System.out.println("Hủy thanh toán");
        if (timer != null) {
            timer.stop();
        }
        
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
            javafx.scene.control.Alert.AlertType.CONFIRMATION
        );
        alert.setTitle("Xác nhận hủy");
        alert.setHeaderText("Hủy thanh toán");
        alert.setContentText("Bạn có chắc muốn hủy thanh toán?");
        
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (parentDialog != null) {
                parentDialog.close();
            }
        }
    }
}