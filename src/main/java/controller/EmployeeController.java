package controller;

import dao.UserDAO;
import entity.User;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;
import java.util.Optional;

public class EmployeeController {
    
    @FXML private TableView<User> employeeTable;
    @FXML private TableColumn<User, Integer> colId;
    @FXML private TableColumn<User, String> colUsername;
    @FXML private TableColumn<User, String> colFullName;
    @FXML private TableColumn<User, String> colEmail;
    @FXML private TableColumn<User, String> colPhone;
    @FXML private TableColumn<User, User.UserRole> colRole;
    @FXML private TableColumn<User, Boolean> colStatus;
    
    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private TextField txtFullName;
    @FXML private TextField txtEmail;
    @FXML private TextField txtPhone;
    @FXML private TextArea txtAddress;
    @FXML private ComboBox<User.UserRole> cbRole;
    @FXML private CheckBox chkStatus;
    
    private UserDAO userDAO = new UserDAO();
    private ObservableList<User> userList = FXCollections.observableArrayList();
    private User selectedUser;
    
    @FXML
    private void initialize() {
        setupTable();
        setupRoleCombo();
        loadEmployees();
    }
    
    private void setupTable() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colUsername.setCellValueFactory(new PropertyValueFactory<>("username"));
        colFullName.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colRole.setCellValueFactory(new PropertyValueFactory<>("role"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        
        employeeTable.setItems(userList);
        
        employeeTable.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldVal, newVal) -> {
                if (newVal != null) {
                    selectedUser = newVal;
                    showEmployeeDetails(newVal);
                }
            });
    }
    
    private void setupRoleCombo() {
        cbRole.getItems().setAll(User.UserRole.values());
    }
    
    private void loadEmployees() {
        try {
            userList.clear();
            List<User> users = userDAO.findAll();
            if (users != null) {
                userList.addAll(users);
                System.out.println("Đã load " + users.size() + " nhân viên");
            }
        } catch (Exception e) {
            System.err.println("Lỗi loadEmployees: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void showEmployeeDetails(User user) {
        txtUsername.setText(user.getUsername());
        txtUsername.setDisable(true);
        txtPassword.clear();
        txtFullName.setText(user.getFullName());
        txtEmail.setText(user.getEmail());
        txtPhone.setText(user.getPhone());
        txtAddress.setText(user.getAddress());
        cbRole.setValue(user.getRole());
        chkStatus.setSelected(user.isStatus());
    }
    
    @FXML
    private void handleAdd() {
        clearForm();
        txtUsername.setDisable(false);
        selectedUser = null;
    }
    
    @FXML
    private void handleSave() {
        if (!validateInput()) {
            return;
        }
        
        try {
            System.out.println("=== BẮT ĐẦU LƯU NHÂN VIÊN ===");
            
            User user = selectedUser != null ? selectedUser : new User();
            user.setUsername(txtUsername.getText().trim());
            
            if (!txtPassword.getText().isEmpty()) {
                user.setPassword(txtPassword.getText());
            } else if (selectedUser == null) {
                user.setPassword("123456");
            }
            
            user.setFullName(txtFullName.getText().trim());
            user.setEmail(txtEmail.getText().trim());
            user.setPhone(txtPhone.getText().trim());
            user.setAddress(txtAddress.getText());
            user.setRole(cbRole.getValue());
            user.setStatus(chkStatus.isSelected());
            
            if (selectedUser == null) {
                System.out.println("Thêm mới nhân viên: " + user.getUsername());
                if (userDAO.findByUsername(user.getUsername()) != null) {
                    showAlert("Lỗi", "Tên đăng nhập đã tồn tại!");
                    return;
                }
                userDAO.save(user);
                showAlert("Thông báo", "Thêm nhân viên thành công!");
            } else {
                System.out.println("Cập nhật nhân viên: " + user.getUsername());
                userDAO.update(user);
                showAlert("Thông báo", "Cập nhật nhân viên thành công!");
            }
            
            loadEmployees();
            clearForm();
            System.out.println("=== LƯU NHÂN VIÊN THÀNH CÔNG ===");
            
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Lỗi", "Lưu nhân viên thất bại: " + e.getMessage());
        }
    }
    
    @FXML
    private void handleDelete() {
        if (selectedUser == null) {
            showAlert("Lỗi", "Vui lòng chọn nhân viên cần xóa!");
            return;
        }
        
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Xác nhận");
        confirm.setHeaderText("Xóa nhân viên");
        confirm.setContentText("Bạn có chắc muốn xóa nhân viên " + selectedUser.getFullName() + "?");
        
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                userDAO.delete(selectedUser.getId());
                loadEmployees();
                clearForm();
                showAlert("Thông báo", "Xóa nhân viên thành công!");
            } catch (Exception e) {
                showAlert("Lỗi", "Không thể xóa nhân viên: " + e.getMessage());
            }
        }
    }
    
    @FXML
    private void handleClear() {
        clearForm();
        txtUsername.setDisable(false);
    }
    
    @FXML
    private void handleResetPassword() {
        if (selectedUser == null) {
            showAlert("Lỗi", "Vui lòng chọn nhân viên!");
            return;
        }
        
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Xác nhận");
        confirm.setHeaderText("Reset mật khẩu");
        confirm.setContentText("Bạn có chắc muốn reset mật khẩu về 123456?");
        
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                selectedUser.setPassword("123456");
                userDAO.update(selectedUser);
                showAlert("Thông báo", "Reset mật khẩu thành công! Mật khẩu mới: 123456");
            } catch (Exception e) {
                showAlert("Lỗi", "Reset mật khẩu thất bại: " + e.getMessage());
            }
        }
    }
    
    private boolean validateInput() {
        if (txtUsername.getText().trim().isEmpty()) {
            showAlert("Lỗi", "Tên đăng nhập không được để trống!");
            return false;
        }
        if (selectedUser == null && txtPassword.getText().isEmpty()) {
            showAlert("Lỗi", "Vui lòng nhập mật khẩu!");
            return false;
        }
        if (txtFullName.getText().trim().isEmpty()) {
            showAlert("Lỗi", "Họ tên không được để trống!");
            return false;
        }
        if (cbRole.getValue() == null) {
            showAlert("Lỗi", "Vui lòng chọn vai trò!");
            return false;
        }
        return true;
    }
    
    private void clearForm() {
        txtUsername.clear();
        txtPassword.clear();
        txtFullName.clear();
        txtEmail.clear();
        txtPhone.clear();
        txtAddress.clear();
        cbRole.setValue(User.UserRole.STAFF);
        chkStatus.setSelected(true);
        selectedUser = null;
        employeeTable.getSelectionModel().clearSelection();
    }
    
    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}