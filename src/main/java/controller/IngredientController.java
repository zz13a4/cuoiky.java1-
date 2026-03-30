package controller;

import dao.IngredientDAO;
import entity.Ingredient;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.cell.ProgressBarTableCell;
import javafx.scene.paint.Color;
import javafx.util.Callback;

import java.util.List;
import java.util.Optional;

public class IngredientController {
    
    @FXML private TableView<Ingredient> ingredientTable;
    @FXML private TableColumn<Ingredient, Integer> colId;
    @FXML private TableColumn<Ingredient, String> colCode;
    @FXML private TableColumn<Ingredient, String> colName;
    @FXML private TableColumn<Ingredient, String> colUnit;
    @FXML private TableColumn<Ingredient, Double> colQuantity;
    @FXML private TableColumn<Ingredient, Double> colMinQuantity;
    @FXML private TableColumn<Ingredient, Double> colStockPercent;
    @FXML private TableColumn<Ingredient, String> colStockStatus;
    @FXML private TableColumn<Ingredient, Double> colPrice;
    @FXML private TableColumn<Ingredient, String> colSupplier;
    @FXML private TableColumn<Ingredient, Boolean> colStatus;
    
    @FXML private TextField txtCode;
    @FXML private TextField txtName;
    @FXML private TextField txtUnit;
    @FXML private TextField txtQuantity;
    @FXML private TextField txtMinQuantity;
    @FXML private TextField txtPrice;
    @FXML private TextField txtSupplier;
    @FXML private CheckBox chkStatus;
    @FXML private Label lblLowStockWarning;
    @FXML private ProgressBar stockProgressBar;
    
    private IngredientDAO ingredientDAO = new IngredientDAO();
    private ObservableList<Ingredient> ingredientList = FXCollections.observableArrayList();
    private Ingredient selectedIngredient;
    
    @FXML
    private void initialize() {
        try {
            setupTable();
            loadIngredients();
            setupProgressBar();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Lỗi", "Khởi tạo thất bại: " + e.getMessage());
        }
    }
    
    private void setupTable() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colCode.setCellValueFactory(new PropertyValueFactory<>("code"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colUnit.setCellValueFactory(new PropertyValueFactory<>("unit"));
        colQuantity.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        colMinQuantity.setCellValueFactory(new PropertyValueFactory<>("minQuantity"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        colSupplier.setCellValueFactory(new PropertyValueFactory<>("supplier"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        
        // ========== THÊM MỚI - CỘT PHẦN TRĂM TỒN KHO ==========
        colStockPercent.setCellValueFactory(new PropertyValueFactory<>("stockPercent"));
        colStockPercent.setCellFactory(column -> new TableCell<Ingredient, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    ProgressBar pb = new ProgressBar(item / 100);
                    pb.setPrefWidth(80);
                    if (item <= 0) {
                        pb.setStyle("-fx-accent: #e74c3c;");
                        setTextFill(Color.web("#e74c3c"));
                        setText("0%");
                    } else if (item < 30) {
                        pb.setStyle("-fx-accent: #f39c12;");
                        setTextFill(Color.web("#f39c12"));
                        setText(String.format("%.0f%%", item));
                    } else if (item < 70) {
                        pb.setStyle("-fx-accent: #3498db;");
                        setTextFill(Color.web("#3498db"));
                        setText(String.format("%.0f%%", item));
                    } else {
                        pb.setStyle("-fx-accent: #27ae60;");
                        setTextFill(Color.web("#27ae60"));
                        setText(String.format("%.0f%%", item));
                    }
                    setGraphic(pb);
                }
            }
        });
        // ========== KẾT THÚC ==========
        
        // ========== THÊM MỚI - CỘT TRẠNG THÁI ==========
        colStockStatus.setCellValueFactory(new PropertyValueFactory<>("stockStatusText"));
        colStockStatus.setCellFactory(column -> new TableCell<Ingredient, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    Ingredient ingredient = getTableView().getItems().get(getIndex());
                    if (ingredient != null) {
                        if (ingredient.getStockPercent() <= 0) {
                            setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                        } else if (ingredient.getStockPercent() < 30) {
                            setStyle("-fx-text-fill: #f39c12; -fx-font-weight: bold;");
                        } else if (ingredient.getStockPercent() < 70) {
                            setStyle("-fx-text-fill: #3498db;");
                        } else {
                            setStyle("-fx-text-fill: #27ae60;");
                        }
                    }
                }
            }
        });
        // ========== KẾT THÚC ==========
        
        ingredientTable.setItems(ingredientList);
        
        ingredientTable.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldVal, newVal) -> {
                if (newVal != null) {
                    selectedIngredient = newVal;
                    showIngredientDetails(newVal);
                }
            });
        
        // Màu nền cho cột số lượng
        colQuantity.setCellFactory(column -> new TableCell<Ingredient, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(String.valueOf(item));
                    int rowIndex = getIndex();
                    if (rowIndex >= 0 && rowIndex < ingredientTable.getItems().size()) {
                        Ingredient ingredient = ingredientTable.getItems().get(rowIndex);
                        if (ingredient != null && ingredient.isLowStock()) {
                            setStyle("-fx-background-color: #ffcccc;");
                        } else {
                            setStyle("");
                        }
                    }
                }
            }
        });
    }
    
    private void setupProgressBar() {
        if (stockProgressBar == null) {
            stockProgressBar = new ProgressBar();
        }
    }
    
    private void loadIngredients() {
        try {
            ingredientList.clear();
            List<Ingredient> ingredients = ingredientDAO.findAll();
            if (ingredients != null) {
                ingredientList.addAll(ingredients);
                System.out.println("Đã load " + ingredients.size() + " nguyên liệu");
            }
            checkLowStock();
        } catch (Exception e) {
            System.err.println("Lỗi load nguyên liệu: " + e.getMessage());
            e.printStackTrace();
            showAlert("Lỗi", "Không thể tải nguyên liệu: " + e.getMessage());
        }
    }
    
    private void checkLowStock() {
        try {
            List<Ingredient> lowStockIngredients = ingredientDAO.findLowStock();
            long lowStockCount = lowStockIngredients.size();
            
            if (lowStockCount > 0) {
                StringBuilder warning = new StringBuilder();
                warning.append("⚠️ CẢNH BÁO: Có ").append(lowStockCount).append(" nguyên liệu dưới ngưỡng!\n\n");
                
                for (Ingredient ing : lowStockIngredients) {
                    warning.append(String.format("• %s: %.2f/%.2f %s (thiếu %.2f %s)\n",
                        ing.getName(),
                        ing.getQuantity(),
                        ing.getMinQuantity(),
                        ing.getUnit(),
                        ing.getMinQuantity() - ing.getQuantity(),
                        ing.getUnit()));
                }
                warning.append("\nVui lòng nhập kho ngay!");
                
                lblLowStockWarning.setText(warning.toString());
                lblLowStockWarning.setStyle("-fx-text-fill: red; -fx-font-weight: bold; -fx-background-color: #ffe6e6; -fx-padding: 8; -fx-border-color: #e74c3c; -fx-border-radius: 5;");
                lblLowStockWarning.setWrapText(true);
            } else {
                lblLowStockWarning.setText("✓ Tất cả nguyên liệu đều đạt ngưỡng tối thiểu");
                lblLowStockWarning.setStyle("-fx-text-fill: green; -fx-background-color: #e8f5e9; -fx-padding: 8; -fx-border-color: #27ae60; -fx-border-radius: 5;");
            }
        } catch (Exception e) {
            lblLowStockWarning.setText("⚠️ Không thể kiểm tra tồn kho");
            e.printStackTrace();
        }
    }
    
    private void showIngredientDetails(Ingredient ingredient) {
        if (ingredient == null) return;
        
        txtCode.setText(ingredient.getCode() != null ? ingredient.getCode() : "");
        txtName.setText(ingredient.getName() != null ? ingredient.getName() : "");
        txtUnit.setText(ingredient.getUnit() != null ? ingredient.getUnit() : "");
        txtQuantity.setText(String.valueOf(ingredient.getQuantity()));
        txtMinQuantity.setText(String.valueOf(ingredient.getMinQuantity()));
        txtPrice.setText(String.valueOf(ingredient.getPrice()));
        txtSupplier.setText(ingredient.getSupplier() != null ? ingredient.getSupplier() : "");
        chkStatus.setSelected(ingredient.isStatus());
        
        // Cập nhật progress bar
        if (stockProgressBar != null) {
            double percent = ingredient.getStockPercent();
            stockProgressBar.setProgress(percent / 100);
            if (percent <= 0) {
                stockProgressBar.setStyle("-fx-accent: #e74c3c;");
            } else if (percent < 30) {
                stockProgressBar.setStyle("-fx-accent: #f39c12;");
            } else if (percent < 70) {
                stockProgressBar.setStyle("-fx-accent: #3498db;");
            } else {
                stockProgressBar.setStyle("-fx-accent: #27ae60;");
            }
        }
    }
    
    @FXML
    private void handleAdd() {
        clearForm();
        selectedIngredient = null;
        txtCode.setText(generateIngredientCode());
        txtCode.setDisable(false);
        txtName.requestFocus();
    }
    
    @FXML
    private void handleSave() {
        if (!validateInput()) {
            return;
        }
        
        try {
            System.out.println("=== BẮT ĐẦU LƯU NGUYÊN LIỆU ===");
            
            Ingredient ingredient = selectedIngredient != null ? selectedIngredient : new Ingredient();
            ingredient.setCode(txtCode.getText().trim());
            ingredient.setName(txtName.getText().trim());
            ingredient.setUnit(txtUnit.getText().trim());
            
            try {
                ingredient.setQuantity(Double.parseDouble(txtQuantity.getText().trim()));
            } catch (NumberFormatException e) {
                ingredient.setQuantity(0);
            }
            
            try {
                ingredient.setMinQuantity(Double.parseDouble(txtMinQuantity.getText().trim()));
            } catch (NumberFormatException e) {
                ingredient.setMinQuantity(0);
            }
            
            try {
                ingredient.setPrice(Double.parseDouble(txtPrice.getText().trim()));
            } catch (NumberFormatException e) {
                ingredient.setPrice(0);
            }
            
            ingredient.setSupplier(txtSupplier.getText().trim());
            ingredient.setStatus(chkStatus.isSelected());
            
            if (selectedIngredient == null) {
                System.out.println("Thêm mới nguyên liệu: " + ingredient.getName());
                Ingredient existing = ingredientDAO.findByCode(ingredient.getCode());
                if (existing != null) {
                    showAlert("Lỗi", "Mã nguyên liệu đã tồn tại!");
                    return;
                }
                ingredientDAO.save(ingredient);
                showAlert("Thông báo", "Thêm nguyên liệu thành công!");
            } else {
                System.out.println("Cập nhật nguyên liệu: " + ingredient.getName());
                ingredientDAO.update(ingredient);
                showAlert("Thông báo", "Cập nhật nguyên liệu thành công!");
            }
            
            loadIngredients();
            clearForm();
            System.out.println("=== LƯU NGUYÊN LIỆU THÀNH CÔNG ===");
            
        } catch (NumberFormatException e) {
            showAlert("Lỗi", "Số lượng hoặc giá tiền không hợp lệ!");
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Lỗi", "Lưu nguyên liệu thất bại: " + e.getMessage());
        }
    }
    
    @FXML
    private void handleDelete() {
        if (selectedIngredient == null) {
            showAlert("Lỗi", "Vui lòng chọn nguyên liệu cần xóa!");
            return;
        }
        
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Xác nhận xóa");
        confirm.setHeaderText("Xóa nguyên liệu: " + selectedIngredient.getName());
        confirm.setContentText("Bạn có chắc chắn muốn xóa nguyên liệu này không?");
        
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                ingredientDAO.delete(selectedIngredient.getId());
                loadIngredients();
                clearForm();
                showAlert("Thông báo", "Xóa nguyên liệu thành công!");
            } catch (Exception e) {
                showAlert("Lỗi", "Không thể xóa nguyên liệu: " + e.getMessage());
            }
        }
    }
    
    @FXML
    private void handleClear() {
        clearForm();
        txtCode.setDisable(false);
    }
    
    @FXML
    private void handleImport() {
        if (selectedIngredient == null) {
            showAlert("Lỗi", "Vui lòng chọn nguyên liệu cần nhập!");
            return;
        }
        
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Nhập nguyên liệu");
        dialog.setHeaderText("Nguyên liệu: " + selectedIngredient.getName());
        dialog.setContentText("Số lượng nhập thêm (" + selectedIngredient.getUnit() + "):");
        
        Optional<String> result = dialog.showAndWait();
        if (result.isPresent()) {
            try {
                double quantity = Double.parseDouble(result.get());
                if (quantity > 0) {
                    double oldQuantity = selectedIngredient.getQuantity();
                    double newQuantity = oldQuantity + quantity;
                    selectedIngredient.setQuantity(newQuantity);
                    ingredientDAO.update(selectedIngredient);
                    loadIngredients();
                    
                    // Hiển thị thông báo chi tiết
                    double percentBefore = (oldQuantity / selectedIngredient.getMinQuantity()) * 100;
                    double percentAfter = (newQuantity / selectedIngredient.getMinQuantity()) * 100;
                    
                    showAlert("Thông báo", "Nhập kho thành công!\n\n" +
                             selectedIngredient.getName() + ": " + oldQuantity + " → " + newQuantity + " " + selectedIngredient.getUnit() + "\n" +
                             "Tồn kho: " + String.format("%.0f%%", percentBefore) + " → " + String.format("%.0f%%", percentAfter));
                } else {
                    showAlert("Lỗi", "Số lượng phải lớn hơn 0!");
                }
            } catch (NumberFormatException e) {
                showAlert("Lỗi", "Số lượng không hợp lệ!");
            } catch (Exception e) {
                showAlert("Lỗi", "Nhập kho thất bại: " + e.getMessage());
            }
        }
    }
    
    @FXML
    private void handleCheckAllLowStock() {
        List<Ingredient> lowStockIngredients = ingredientDAO.findLowStock();
        if (lowStockIngredients.isEmpty()) {
            showAlert("Thông báo", "Không có nguyên liệu nào dưới ngưỡng!");
            return;
        }
        
        StringBuilder content = new StringBuilder();
        content.append("═══════════════════════════════════\n");
        content.append("     DANH SÁCH NGUYÊN LIỆU SẮP HẾT\n");
        content.append("═══════════════════════════════════\n\n");
        
        for (Ingredient ing : lowStockIngredients) {
            content.append(String.format("• %s\n", ing.getName()));
            content.append(String.format("  Mã: %s\n", ing.getCode()));
            content.append(String.format("  Tồn: %.2f %s\n", ing.getQuantity(), ing.getUnit()));
            content.append(String.format("  Ngưỡng: %.2f %s\n", ing.getMinQuantity(), ing.getUnit()));
            content.append(String.format("  Thiếu: %.2f %s\n", ing.getMinQuantity() - ing.getQuantity(), ing.getUnit()));
            content.append("───────────────────────────────\n");
        }
        
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Cảnh báo tồn kho");
        alert.setHeaderText("⚠️ CÓ " + lowStockIngredients.size() + " NGUYÊN LIỆU DƯỚI NGƯỠNG ⚠️");
        
        TextArea textArea = new TextArea(content.toString());
        textArea.setEditable(false);
        textArea.setPrefWidth(450);
        textArea.setPrefHeight(350);
        textArea.setStyle("-fx-font-family: monospace; -fx-font-size: 12px;");
        
        alert.getDialogPane().setContent(textArea);
        alert.showAndWait();
    }
    
    private String generateIngredientCode() {
        return "NL" + System.currentTimeMillis();
    }
    
    private boolean validateInput() {
        if (txtCode.getText().trim().isEmpty()) {
            showAlert("Lỗi", "Mã nguyên liệu không được để trống!");
            return false;
        }
        if (txtName.getText().trim().isEmpty()) {
            showAlert("Lỗi", "Tên nguyên liệu không được để trống!");
            return false;
        }
        if (txtUnit.getText().trim().isEmpty()) {
            showAlert("Lỗi", "Đơn vị tính không được để trống!");
            return false;
        }
        return true;
    }
    
    private void clearForm() {
        txtCode.clear();
        txtName.clear();
        txtUnit.clear();
        txtQuantity.clear();
        txtMinQuantity.clear();
        txtPrice.clear();
        txtSupplier.clear();
        chkStatus.setSelected(true);
        selectedIngredient = null;
        ingredientTable.getSelectionModel().clearSelection();
        if (stockProgressBar != null) {
            stockProgressBar.setProgress(0);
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