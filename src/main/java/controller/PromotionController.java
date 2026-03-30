package controller;

import dao.PromotionDAO;
import entity.Promotion;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Optional;

public class PromotionController {
    
    @FXML private TableView<Promotion> promotionTable;
    @FXML private TableColumn<Promotion, Integer> colId;
    @FXML private TableColumn<Promotion, String> colCode;
    @FXML private TableColumn<Promotion, String> colName;
    @FXML private TableColumn<Promotion, String> colDiscountType;
    @FXML private TableColumn<Promotion, Double> colDiscountValue;
    @FXML private TableColumn<Promotion, Double> colMinOrder;
    @FXML private TableColumn<Promotion, Date> colStartDate;
    @FXML private TableColumn<Promotion, Date> colEndDate;
    @FXML private TableColumn<Promotion, Integer> colQuantity;
    @FXML private TableColumn<Promotion, Integer> colUsed;
    @FXML private TableColumn<Promotion, Boolean> colStatus;
    
    @FXML private TextField txtCode;
    @FXML private TextField txtName;
    @FXML private ComboBox<Promotion.DiscountType> cbDiscountType;
    @FXML private TextField txtDiscountValue;
    @FXML private TextField txtMinOrder;
    @FXML private DatePicker dpStartDate;
    @FXML private DatePicker dpEndDate;
    @FXML private TextField txtQuantity;
    @FXML private CheckBox chkStatus;
    
    private PromotionDAO promotionDAO = new PromotionDAO();
    private ObservableList<Promotion> promotionList = FXCollections.observableArrayList();
    private Promotion selectedPromotion;
    
    @FXML
    private void initialize() {
        try {
            setupTable();
            setupDiscountType();
            loadPromotions();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Lỗi", "Khởi tạo thất bại: " + e.getMessage());
        }
    }
    
    private void setupTable() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colCode.setCellValueFactory(new PropertyValueFactory<>("code"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colDiscountType.setCellValueFactory(new PropertyValueFactory<>("discountType"));
        colDiscountValue.setCellValueFactory(new PropertyValueFactory<>("discountValue"));
        colMinOrder.setCellValueFactory(new PropertyValueFactory<>("minOrderAmount"));
        colStartDate.setCellValueFactory(new PropertyValueFactory<>("startDate"));
        colEndDate.setCellValueFactory(new PropertyValueFactory<>("endDate"));
        colQuantity.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        colUsed.setCellValueFactory(new PropertyValueFactory<>("usedCount"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        
        promotionTable.setItems(promotionList);
        
        promotionTable.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldVal, newVal) -> {
                if (newVal != null) {
                    selectedPromotion = newVal;
                    showPromotionDetails(newVal);
                }
            });
    }
    
    private void setupDiscountType() {
        cbDiscountType.getItems().setAll(Promotion.DiscountType.values());
        cbDiscountType.setValue(Promotion.DiscountType.PERCENT);
    }
    
    private void loadPromotions() {
        try {
            promotionList.clear();
            List<Promotion> promotions = promotionDAO.findAll();
            if (promotions != null) {
                promotionList.addAll(promotions);
                System.out.println("Đã load " + promotions.size() + " khuyến mãi");
            }
        } catch (Exception e) {
            System.err.println("Lỗi loadPromotions: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void showPromotionDetails(Promotion promotion) {
        if (promotion == null) return;
        
        txtCode.setText(promotion.getCode());
        txtName.setText(promotion.getName());
        cbDiscountType.setValue(promotion.getDiscountType());
        txtDiscountValue.setText(String.valueOf(promotion.getDiscountValue()));
        txtMinOrder.setText(String.valueOf(promotion.getMinOrderAmount()));
        
        dpStartDate.setValue(promotion.getStartDate().toInstant()
            .atZone(ZoneId.systemDefault()).toLocalDate());
        dpEndDate.setValue(promotion.getEndDate().toInstant()
            .atZone(ZoneId.systemDefault()).toLocalDate());
        
        txtQuantity.setText(promotion.getQuantity() == -1 ? "" : String.valueOf(promotion.getQuantity()));
        chkStatus.setSelected(promotion.isStatus());
    }
    
    @FXML
    private void handleAdd() {
        clearForm();
        selectedPromotion = null;
        txtCode.setText(generatePromotionCode());
        txtCode.setDisable(false);
    }
    
    @FXML
    private void handleSave() {
        if (!validateInput()) {
            return;
        }
        
        try {
            System.out.println("=== BẮT ĐẦU LƯU KHUYẾN MÃI ===");
            
            Promotion promotion = selectedPromotion != null ? selectedPromotion : new Promotion();
            promotion.setCode(txtCode.getText().trim());
            promotion.setName(txtName.getText().trim());
            promotion.setDiscountType(cbDiscountType.getValue());
            promotion.setDiscountValue(Double.parseDouble(txtDiscountValue.getText()));
            
            if (!txtMinOrder.getText().trim().isEmpty()) {
                promotion.setMinOrderAmount(Double.parseDouble(txtMinOrder.getText()));
            } else {
                promotion.setMinOrderAmount(0);
            }
            
            promotion.setStartDate(Date.from(dpStartDate.getValue().atStartOfDay(ZoneId.systemDefault()).toInstant()));
            promotion.setEndDate(Date.from(dpEndDate.getValue().atStartOfDay(ZoneId.systemDefault()).toInstant()));
            
            if (txtQuantity.getText().trim().isEmpty()) {
                promotion.setQuantity(-1);
            } else {
                promotion.setQuantity(Integer.parseInt(txtQuantity.getText()));
            }
            
            promotion.setStatus(chkStatus.isSelected());
            
            if (selectedPromotion == null) {
                System.out.println("Thêm mới khuyến mãi: " + promotion.getName());
                promotionDAO.save(promotion);
                showAlert("Thông báo", "Thêm khuyến mãi thành công!");
            } else {
                System.out.println("Cập nhật khuyến mãi: " + promotion.getName());
                promotionDAO.update(promotion);
                showAlert("Thông báo", "Cập nhật khuyến mãi thành công!");
            }
            
            loadPromotions();
            clearForm();
            System.out.println("=== LƯU KHUYẾN MÃI THÀNH CÔNG ===");
            
        } catch (NumberFormatException e) {
            showAlert("Lỗi", "Giá trị không hợp lệ!");
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Lỗi", "Lưu khuyến mãi thất bại: " + e.getMessage());
        }
    }
    
    @FXML
    private void handleDelete() {
        if (selectedPromotion == null) {
            showAlert("Lỗi", "Vui lòng chọn khuyến mãi cần xóa!");
            return;
        }
        
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Xác nhận");
        confirm.setHeaderText("Xóa khuyến mãi");
        confirm.setContentText("Bạn có chắc muốn xóa khuyến mãi " + selectedPromotion.getName() + "?");
        
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                promotionDAO.delete(selectedPromotion.getId());
                loadPromotions();
                clearForm();
                showAlert("Thông báo", "Xóa khuyến mãi thành công!");
            } catch (Exception e) {
                showAlert("Lỗi", "Không thể xóa khuyến mãi: " + e.getMessage());
            }
        }
    }
    
    @FXML
    private void handleClear() {
        clearForm();
    }
    
    private String generatePromotionCode() {
        return "KM" + System.currentTimeMillis();
    }
    
    private boolean validateInput() {
        if (txtCode.getText().trim().isEmpty()) {
            showAlert("Lỗi", "Mã khuyến mãi không được để trống!");
            return false;
        }
        if (txtName.getText().trim().isEmpty()) {
            showAlert("Lỗi", "Tên khuyến mãi không được để trống!");
            return false;
        }
        if (cbDiscountType.getValue() == null) {
            showAlert("Lỗi", "Vui lòng chọn loại giảm giá!");
            return false;
        }
        try {
            double value = Double.parseDouble(txtDiscountValue.getText().trim());
            if (value <= 0) {
                showAlert("Lỗi", "Giá trị giảm phải lớn hơn 0!");
                return false;
            }
            if (cbDiscountType.getValue() == Promotion.DiscountType.PERCENT && value > 100) {
                showAlert("Lỗi", "Phần trăm giảm không thể vượt quá 100%!");
                return false;
            }
        } catch (NumberFormatException e) {
            showAlert("Lỗi", "Giá trị giảm không hợp lệ!");
            return false;
        }
        if (dpStartDate.getValue() == null || dpEndDate.getValue() == null) {
            showAlert("Lỗi", "Vui lòng chọn ngày bắt đầu và kết thúc!");
            return false;
        }
        if (dpEndDate.getValue().isBefore(dpStartDate.getValue())) {
            showAlert("Lỗi", "Ngày kết thúc phải sau ngày bắt đầu!");
            return false;
        }
        return true;
    }
    
    private void clearForm() {
        txtCode.clear();
        txtName.clear();
        cbDiscountType.setValue(Promotion.DiscountType.PERCENT);
        txtDiscountValue.clear();
        txtMinOrder.clear();
        dpStartDate.setValue(LocalDate.now());
        dpEndDate.setValue(LocalDate.now().plusMonths(1));
        txtQuantity.clear();
        chkStatus.setSelected(true);
        selectedPromotion = null;
        promotionTable.getSelectionModel().clearSelection();
    }
    
    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}