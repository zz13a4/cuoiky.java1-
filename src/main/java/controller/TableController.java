package controller;

import dao.TableDAO;
import entity.Tables;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.util.List;
import java.util.Optional;

public class TableController {
    
    @FXML private GridPane tableGrid;
    @FXML private TextField txtTableNumber;
    @FXML private TextField txtCapacity;
    @FXML private ComboBox<Tables.TableStatus> cbStatus;
    @FXML private ListView<Tables> tableList;
    
    private TableDAO tableDAO = new TableDAO();
    private ObservableList<Tables> tableObservableList = FXCollections.observableArrayList();
    
    @FXML
    private void initialize() {
        setupStatusCombo();
        setupTableList();
        loadTables();
    }
    
    private void setupStatusCombo() {
        cbStatus.getItems().setAll(Tables.TableStatus.values());
        cbStatus.setValue(Tables.TableStatus.TRONG);
    }
    
    private void setupTableList() {
        tableList.setItems(tableObservableList);
        tableList.setCellFactory(param -> new ListCell<Tables>() {
            @Override
            protected void updateItem(Tables item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText("Bàn " + item.getTableNumber() + " - " + item.getStatusText() + 
                           " (Sức chứa: " + item.getCapacity() + ")");
                }
            }
        });
        
        tableList.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldVal, newVal) -> {
                if (newVal != null) {
                    showTableDetails(newVal);
                }
            });
    }
    
    private void loadTables() {
        try {
            tableObservableList.clear();
            List<Tables> tables = tableDAO.findAll();
            if (tables != null) {
                tableObservableList.addAll(tables);
            }
            refreshGrid();
        } catch (Exception e) {
            System.err.println("Lỗi loadTables: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void refreshGrid() {
        tableGrid.getChildren().clear();
        List<Tables> tables = tableDAO.findAll();
        if (tables == null) return;
        
        int row = 0, col = 0;
        for (Tables table : tables) {
            Button btnTable = createTableButton(table);
            tableGrid.add(btnTable, col, row);
            col++;
            if (col >= 5) {
                col = 0;
                row++;
            }
        }
    }
    
    private Button createTableButton(Tables table) {
        Button btn = new Button("Bàn " + table.getTableNumber() + "\n" + table.getStatusText());
        btn.setPrefSize(120, 100);
        btn.setWrapText(true);
        
        String style = "-fx-font-size: 12px; -fx-text-fill: white; ";
        switch (table.getStatus()) {
            case TRONG:
                style += "-fx-background-color: #27ae60;";
                break;
            case DANG_SU_DUNG:
                style += "-fx-background-color: #e67e22;";
                break;
            case DA_DAT:
                style += "-fx-background-color: #3498db;";
                break;
            case BAO_TRI:
                style += "-fx-background-color: #95a5a6;";
                break;
        }
        btn.setStyle(style);
        btn.setOnAction(e -> showTableDetails(table));
        return btn;
    }
    
    private void showTableDetails(Tables table) {
        txtTableNumber.setText(String.valueOf(table.getTableNumber()));
        txtCapacity.setText(String.valueOf(table.getCapacity()));
        cbStatus.setValue(table.getStatus());
        tableList.getSelectionModel().select(table);
    }
    
    @FXML
    private void handleAdd() {
        clearForm();
    }
    
    @FXML
    private void handleSave() {
        if (!validateInput()) {
            return;
        }
        
        try {
            System.out.println("=== BẮT ĐẦU LƯU BÀN ===");
            
            Tables selected = tableList.getSelectionModel().getSelectedItem();
            Tables table = selected != null ? selected : new Tables();
            
            int tableNumber = Integer.parseInt(txtTableNumber.getText().trim());
            int capacity = Integer.parseInt(txtCapacity.getText().trim());
            
            table.setTableNumber(tableNumber);
            table.setCapacity(capacity);
            table.setStatus(cbStatus.getValue());
            
            if (selected == null) {
                System.out.println("Thêm mới bàn: " + tableNumber);
                Tables existing = tableDAO.findByNumber(tableNumber);
                if (existing != null) {
                    showAlert("Lỗi", "Số bàn đã tồn tại!");
                    return;
                }
                tableDAO.save(table);
                showAlert("Thông báo", "Thêm bàn thành công!");
            } else {
                System.out.println("Cập nhật bàn: " + tableNumber);
                tableDAO.update(table);
                showAlert("Thông báo", "Cập nhật bàn thành công!");
            }
            
            loadTables();
            clearForm();
            System.out.println("=== LƯU BÀN THÀNH CÔNG ===");
            
        } catch (NumberFormatException e) {
            showAlert("Lỗi", "Số bàn hoặc sức chứa không hợp lệ!");
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Lỗi", "Lưu bàn thất bại: " + e.getMessage());
        }
    }
    
    @FXML
    private void handleDelete() {
        Tables selected = tableList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Lỗi", "Vui lòng chọn bàn cần xóa!");
            return;
        }
        
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Xác nhận");
        confirm.setHeaderText("Xóa bàn");
        confirm.setContentText("Bạn có chắc muốn xóa bàn " + selected.getTableNumber() + "?");
        
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                tableDAO.delete(selected.getId());
                loadTables();
                clearForm();
                showAlert("Thông báo", "Xóa bàn thành công!");
            } catch (Exception e) {
                showAlert("Lỗi", "Không thể xóa bàn: " + e.getMessage());
            }
        }
    }
    
    @FXML
    private void handleClear() {
        clearForm();
    }
    
    private boolean validateInput() {
        if (txtTableNumber.getText().trim().isEmpty()) {
            showAlert("Lỗi", "Số bàn không được để trống!");
            return false;
        }
        try {
            Integer.parseInt(txtTableNumber.getText().trim());
        } catch (NumberFormatException e) {
            showAlert("Lỗi", "Số bàn không hợp lệ!");
            return false;
        }
        
        if (txtCapacity.getText().trim().isEmpty()) {
            showAlert("Lỗi", "Sức chứa không được để trống!");
            return false;
        }
        try {
            Integer.parseInt(txtCapacity.getText().trim());
        } catch (NumberFormatException e) {
            showAlert("Lỗi", "Sức chứa không hợp lệ!");
            return false;
        }
        
        if (cbStatus.getValue() == null) {
            showAlert("Lỗi", "Vui lòng chọn trạng thái!");
            return false;
        }
        
        return true;
    }
    
    private void clearForm() {
        txtTableNumber.clear();
        txtCapacity.clear();
        cbStatus.setValue(Tables.TableStatus.TRONG);
        tableList.getSelectionModel().clearSelection();
    }
    
    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}