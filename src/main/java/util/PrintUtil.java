package util;

import entity.Bill;
import entity.BillDetail;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.text.SimpleDateFormat;

public class PrintUtil {
    
    public static void printBill(Bill bill) {
        try {
            System.out.println("=== HIỂN THỊ HÓA ĐƠN ===");
            
            Stage stage = new Stage();
            stage.setTitle("Hóa đơn - " + bill.getBillCode());
            stage.initModality(Modality.APPLICATION_MODAL);
            
            // Tạo nội dung chính
            BorderPane root = new BorderPane();
            root.setStyle("-fx-background-color: white;");
            
            // ========== PHẦN ĐẦU ==========
            VBox topBox = new VBox(5);
            topBox.setAlignment(Pos.CENTER);
            topBox.setPadding(new Insets(15, 20, 10, 20));
            
            Label titleLabel = new Label("🧾 HÓA ĐƠN THANH TOÁN");
            titleLabel.setFont(Font.font("System", FontWeight.BOLD, 24));
            titleLabel.setStyle("-fx-text-fill: #2c3e50;");
            
            Label cafeLabel = new Label("QUÁN CAFE");
            cafeLabel.setFont(Font.font("System", FontWeight.BOLD, 18));
            cafeLabel.setStyle("-fx-text-fill: #e67e22;");
            
            Separator separator = new Separator();
            
            topBox.getChildren().addAll(titleLabel, cafeLabel, separator);
            
            // ========== PHẦN GIỮA ==========
            VBox centerBox = new VBox(10);
            centerBox.setPadding(new Insets(10, 20, 10, 20));
            centerBox.setStyle("-fx-background-color: white;");
            
            // Thông tin hóa đơn
            GridPane infoGrid = new GridPane();
            infoGrid.setHgap(20);
            infoGrid.setVgap(8);
            infoGrid.setPadding(new Insets(0, 0, 10, 0));
            
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
            
            int row = 0;
            infoGrid.add(new Label("Mã hóa đơn:"), 0, row);
            Label lblBillCode = new Label(bill.getBillCode());
            lblBillCode.setStyle("-fx-font-weight: bold; -fx-text-fill: #2c3e50;");
            infoGrid.add(lblBillCode, 1, row);
            row++;
            
            infoGrid.add(new Label("Bàn:"), 0, row);
            infoGrid.add(new Label("Bàn " + bill.getTable().getTableNumber()), 1, row);
            row++;
            
            infoGrid.add(new Label("Nhân viên:"), 0, row);
            infoGrid.add(new Label(bill.getUser().getFullName()), 1, row);
            row++;
            
            infoGrid.add(new Label("Ngày:"), 0, row);
            infoGrid.add(new Label(sdf.format(bill.getCreatedAt())), 1, row);
            row++;
            
            infoGrid.add(new Label("Khách hàng:"), 0, row);
            String customerName = (bill.getCustomerName() != null && !bill.getCustomerName().isEmpty()) 
                    ? bill.getCustomerName() : "Khách lẻ";
            infoGrid.add(new Label(customerName), 1, row);
            row++;
            
            if (bill.getCustomerPhone() != null && !bill.getCustomerPhone().isEmpty()) {
                infoGrid.add(new Label("SĐT:"), 0, row);
                infoGrid.add(new Label(bill.getCustomerPhone()), 1, row);
                row++;
            }
            
            centerBox.getChildren().add(infoGrid);
            
            // Bảng sản phẩm
            Separator sep1 = new Separator();
            centerBox.getChildren().add(sep1);
            
            GridPane headerGrid = new GridPane();
            headerGrid.setHgap(10);
            headerGrid.setPadding(new Insets(5, 0, 5, 0));
            headerGrid.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #dee2e6;");
            
            Label col1 = new Label("STT");
            col1.setStyle("-fx-font-weight: bold;");
            col1.setPrefWidth(50);
            Label col2 = new Label("Tên sản phẩm");
            col2.setStyle("-fx-font-weight: bold;");
            col2.setPrefWidth(300);
            Label col3 = new Label("SL");
            col3.setStyle("-fx-font-weight: bold;");
            col3.setPrefWidth(60);
            Label col4 = new Label("Đơn giá");
            col4.setStyle("-fx-font-weight: bold;");
            col4.setPrefWidth(120);
            Label col5 = new Label("Thành tiền");
            col5.setStyle("-fx-font-weight: bold;");
            col5.setPrefWidth(150);
            
            headerGrid.add(col1, 0, 0);
            headerGrid.add(col2, 1, 0);
            headerGrid.add(col3, 2, 0);
            headerGrid.add(col4, 3, 0);
            headerGrid.add(col5, 4, 0);
            
            centerBox.getChildren().add(headerGrid);
            
            // Chi tiết sản phẩm
            VBox detailsBox = new VBox(2);
            int stt = 1;
            for (BillDetail detail : bill.getDetails()) {
                GridPane detailRow = new GridPane();
                detailRow.setHgap(10);
                detailRow.setPadding(new Insets(3, 0, 3, 0));
                
                Label lblStt = new Label(String.valueOf(stt++));
                lblStt.setPrefWidth(50);
                Label lblName = new Label(detail.getProduct().getName());
                lblName.setPrefWidth(300);
                lblName.setWrapText(true);
                Label lblQty = new Label(String.valueOf(detail.getQuantity()));
                lblQty.setPrefWidth(60);
                Label lblPrice = new Label(String.format("%,.0fđ", detail.getPrice()));
                lblPrice.setPrefWidth(120);
                Label lblTotal = new Label(String.format("%,.0fđ", detail.getPrice() * detail.getQuantity()));
                lblTotal.setPrefWidth(150);
                
                detailRow.add(lblStt, 0, 0);
                detailRow.add(lblName, 1, 0);
                detailRow.add(lblQty, 2, 0);
                detailRow.add(lblPrice, 3, 0);
                detailRow.add(lblTotal, 4, 0);
                
                detailsBox.getChildren().add(detailRow);
            }
            centerBox.getChildren().add(detailsBox);
            
            // Tổng cộng
            Separator sep2 = new Separator();
            centerBox.getChildren().add(sep2);
            
            VBox totalBox = new VBox(5);
            totalBox.setAlignment(Pos.BOTTOM_RIGHT);
            totalBox.setPadding(new Insets(10, 0, 10, 0));
            
            HBox subtotalRow = new HBox(20);
            subtotalRow.setAlignment(Pos.CENTER_RIGHT);
            subtotalRow.getChildren().addAll(
                new Label("Tạm tính:"),
                new Label(String.format("%,.0fđ", bill.getSubtotal()))
            );
            totalBox.getChildren().add(subtotalRow);
            
            if (bill.getDiscountAmount() > 0) {
                HBox discountRow = new HBox(20);
                discountRow.setAlignment(Pos.CENTER_RIGHT);
                discountRow.getChildren().addAll(
                    new Label("Giảm giá:"),
                    new Label(String.format("%,.0fđ", bill.getDiscountAmount()))
                );
                ((Label)discountRow.getChildren().get(1)).setStyle("-fx-text-fill: #27ae60;");
                totalBox.getChildren().add(discountRow);
            }
            
            if (bill.getPromotion() != null) {
                HBox promoRow = new HBox(20);
                promoRow.setAlignment(Pos.CENTER_RIGHT);
                promoRow.getChildren().addAll(
                    new Label("Mã KM:"),
                    new Label(bill.getPromotion().getCode() + " - " + bill.getPromotion().getName())
                );
                ((Label)promoRow.getChildren().get(1)).setStyle("-fx-text-fill: #3498db; -fx-font-size: 11px;");
                totalBox.getChildren().add(promoRow);
            }
            
            HBox totalRow = new HBox(20);
            totalRow.setAlignment(Pos.CENTER_RIGHT);
            Label totalLabel = new Label("TỔNG CỘNG:");
            totalLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #e74c3c;");
            Label totalAmount = new Label(String.format("%,.0fđ", bill.getTotalAmount()));
            totalAmount.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #e74c3c;");
            totalRow.getChildren().addAll(totalLabel, totalAmount);
            totalBox.getChildren().add(totalRow);
            
            HBox paymentRow = new HBox(20);
            paymentRow.setAlignment(Pos.CENTER_RIGHT);
            paymentRow.getChildren().addAll(
                new Label("Phương thức:"),
                new Label(bill.getPaymentMethodText())
            );
            totalBox.getChildren().add(paymentRow);
            
            centerBox.getChildren().add(totalBox);
            
            // Ghi chú
            if (bill.getNote() != null && !bill.getNote().isEmpty()) {
                Separator sep3 = new Separator();
                centerBox.getChildren().add(sep3);
                
                VBox noteBox = new VBox(5);
                noteBox.setPadding(new Insets(5, 0, 5, 0));
                noteBox.getChildren().addAll(
                    new Label("Ghi chú:"),
                    new TextArea(bill.getNote())
                );
                ((TextArea)noteBox.getChildren().get(1)).setEditable(false);
                ((TextArea)noteBox.getChildren().get(1)).setPrefRowCount(2);
                ((TextArea)noteBox.getChildren().get(1)).setWrapText(true);
                ((TextArea)noteBox.getChildren().get(1)).setStyle("-fx-background-color: #f8f9fa;");
                
                centerBox.getChildren().add(noteBox);
            }
            
            // Lời cảm ơn
            Separator sep4 = new Separator();
            centerBox.getChildren().add(sep4);
            
            VBox thankBox = new VBox(5);
            thankBox.setAlignment(Pos.CENTER);
            thankBox.setPadding(new Insets(10, 0, 10, 0));
            
            Label thankLabel = new Label("CẢM ƠN QUÝ KHÁCH!");
            thankLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #e67e22;");
            Label hopeLabel = new Label("Hẹn gặp lại quý khách");
            hopeLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #7f8c8d;");
            
            thankBox.getChildren().addAll(thankLabel, hopeLabel);
            centerBox.getChildren().add(thankBox);
            
            // ScrollPane cho phần giữa
            ScrollPane scrollPane = new ScrollPane(centerBox);
            scrollPane.setFitToWidth(true);
            scrollPane.setStyle("-fx-background-color: white;");
            
            root.setTop(topBox);
            root.setCenter(scrollPane);
            
            // ========== PHẦN CUỐI ==========
            HBox bottomBox = new HBox(20);
            bottomBox.setAlignment(Pos.CENTER);
            bottomBox.setPadding(new Insets(15, 20, 15, 20));
            bottomBox.setStyle("-fx-background-color: #ecf0f1;");
            
            // SỬA: Nút In hóa đơn - Hiện ra hóa đơn đơn giản
            Button btnPrint = new Button("🖨️ In hóa đơn");
            btnPrint.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 8 15;");
            btnPrint.setOnAction(e -> {
                // Hiển thị hóa đơn đơn giản dạng text
                showSimpleBill(bill);
            });
            
            Button btnSave = new Button("💾 Lưu file");
            btnSave.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 8 15;");
            btnSave.setOnAction(e -> {
                saveBillToFile(bill);
            });
            
            Button btnCopy = new Button("📋 Sao chép");
            btnCopy.setStyle("-fx-background-color: #9b59b6; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 8 15;");
            btnCopy.setOnAction(e -> {
                copyBillToClipboard(bill);
            });
            
            Button btnClose = new Button("✖️ Đóng");
            btnClose.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 8 15;");
            btnClose.setOnAction(e -> stage.close());
            
            bottomBox.getChildren().addAll(btnPrint, btnSave, btnCopy, btnClose);
            
            root.setBottom(bottomBox);
            
            Scene scene = new Scene(root, 750, 650);
            stage.setScene(scene);
            stage.showAndWait();
            
        } catch (Exception e) {
            System.err.println("Lỗi hiển thị hóa đơn: " + e.getMessage());
            e.printStackTrace();
            printBillToConsole(bill);
        }
    }
    
    // ========== THÊM PHƯƠNG THỨC MỚI: Hiển thị hóa đơn đơn giản ==========
    private static void showSimpleBill(Bill bill) {
        Stage simpleStage = new Stage();
        simpleStage.setTitle("In hóa đơn - " + bill.getBillCode());
        simpleStage.initModality(Modality.APPLICATION_MODAL);
        
        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(20));
        vbox.setAlignment(Pos.CENTER);
        
        Label title = new Label("🧾 HÓA ĐƠN THANH TOÁN");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        TextArea textArea = new TextArea(generateBillText(bill));
        textArea.setEditable(false);
        textArea.setPrefWidth(550);
        textArea.setPrefHeight(450);
        textArea.setStyle("-fx-font-family: monospace; -fx-font-size: 13px;");
        
        Button btnClose = new Button("Đóng");
        btnClose.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 20;");
        btnClose.setOnAction(e -> simpleStage.close());
        
        vbox.getChildren().addAll(title, textArea, btnClose);
        
        Scene scene = new Scene(vbox, 600, 600);
        simpleStage.setScene(scene);
        simpleStage.showAndWait();
    }
    // ========== KẾT THÚC PHƯƠNG THỨC MỚI ==========
    
    public static void printBillToConsole(Bill bill) {
        StringBuilder sb = new StringBuilder();
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        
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
        sb.append(String.format("%-25s %3s %10s\n", "Sản phẩm", "SL", "Thành tiền"));
        sb.append("------------------------------\n");
        
        if (bill.getDetails() != null) {
            for (BillDetail detail : bill.getDetails()) {
                String name = detail.getProduct().getName();
                sb.append(String.format("%-25s %3d %10.0f\n", 
                    name, detail.getQuantity(), detail.getPrice() * detail.getQuantity()));
            }
        }
        
        sb.append("------------------------------\n");
        sb.append(String.format("%-25s %10.0f\n", "Tạm tính:", bill.getSubtotal()));
        if (bill.getDiscountAmount() > 0) {
            sb.append(String.format("%-25s %10.0f\n", "Giảm giá:", bill.getDiscountAmount()));
        }
        sb.append(String.format("%-25s %10.0f\n", "Tổng cộng:", bill.getTotalAmount()));
        sb.append("------------------------------\n");
        sb.append("PTTT: ").append(bill.getPaymentMethodText()).append("\n");
        sb.append("==============================\n");
        sb.append("      CẢM ƠN QUÝ KHÁCH!      \n");
        sb.append("\n");
        
        System.out.println(sb.toString());
        System.out.println("✅ Đã in hóa đơn ra console thành công!");
    }
    
    public static void saveBillToFile(Bill bill) {
        try {
            javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
            fileChooser.setTitle("Lưu hóa đơn");
            fileChooser.getExtensionFilters().add(
                new javafx.stage.FileChooser.ExtensionFilter("Text Files", "*.txt")
            );
            fileChooser.setInitialFileName("Hoa_don_" + bill.getBillCode() + ".txt");
            
            java.io.File file = fileChooser.showSaveDialog(null);
            if (file != null) {
                try (java.io.PrintWriter writer = new java.io.PrintWriter(new java.io.FileWriter(file))) {
                    writer.println(generateBillText(bill));
                    
                    Alert alert = new Alert(Alert.AlertType.INFORMATION);
                    alert.setTitle("Thành công");
                    alert.setHeaderText("Lưu hóa đơn thành công!");
                    alert.setContentText("Hóa đơn đã được lưu tại:\n" + file.getAbsolutePath());
                    alert.showAndWait();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Lỗi");
            alert.setHeaderText("Lưu hóa đơn thất bại!");
            alert.setContentText("Chi tiết: " + e.getMessage());
            alert.showAndWait();
        }
    }
    
    public static void copyBillToClipboard(Bill bill) {
        String billContent = generateBillText(bill);
        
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
    
    private static String generateBillText(Bill bill) {
        StringBuilder sb = new StringBuilder();
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        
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