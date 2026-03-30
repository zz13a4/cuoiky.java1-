package controller;

import entity.User;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import service.AuthService;
import java.util.Arrays;
import java.util.List;

public class MainController {
    
    @FXML private BorderPane mainPane;
    @FXML private Label welcomeLabel, userRoleLabel, currentDateLabel;
    
    @FXML private Button btnOrder, btnProduct, btnTable, btnStatistics, 
                         btnEmployee, btnIngredient, btnPromotion, btnHistory;
    
    private List<Button> allMenuButtons;
    private AuthService authService = new AuthService();

    @FXML
    private void initialize() {
        allMenuButtons = Arrays.asList(
            btnOrder, btnProduct, btnTable, btnStatistics, 
            btnEmployee, btnIngredient, btnPromotion, btnHistory
        );

        User currentUser = authService.getCurrentUser();
        if (currentUser != null) {
            welcomeLabel.setText("Xin chào, " + currentUser.getFullName());
            userRoleLabel.setText("Vai trò: " + getRoleDisplayName(currentUser.getRole()));
            setupMenuByRole(currentUser.getRole());
        }
        
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy");
        currentDateLabel.setText("Ngày: " + sdf.format(new java.util.Date()));

        // HIỆN CÂU CHÀO NGAY KHI MỞ
        loadView("home");
    }

    private void setupMenuByRole(User.UserRole role) {
        if (role == User.UserRole.ADMIN) return;
        if (role == User.UserRole.MANAGER) {
            hideButtons(btnStatistics, btnEmployee, btnHistory);
        } else if (role == User.UserRole.STAFF) {
            hideButtons(btnProduct, btnStatistics, btnEmployee, btnIngredient, btnPromotion, btnHistory);
        }
    }

    private void hideButtons(Button... buttons) {
        for (Button btn : buttons) {
            btn.setVisible(false);
            btn.setManaged(false);
        }
    }

    private String getRoleDisplayName(User.UserRole role) {
        if (role == null) return "N/A";
        switch (role) {
            case ADMIN: return "Quản trị viên";
            case MANAGER: return "Quản lý";
            case STAFF: return "Nhân viên";
            default: return role.toString();
        }
    }

    private void handleMenuSelection(Button selectedButton, String viewName) {
        for (Button btn : allMenuButtons) {
            btn.getStyleClass().remove("menu-item-selected");
        }
        selectedButton.getStyleClass().add("menu-item-selected");
        loadView(viewName);
    }

    @FXML private void showOrder() { handleMenuSelection(btnOrder, "order"); }
    @FXML private void showProduct() { handleMenuSelection(btnProduct, "product"); }
    @FXML private void showTable() { handleMenuSelection(btnTable, "table"); }
    @FXML private void showStatistics() { handleMenuSelection(btnStatistics, "statistics"); }
    @FXML private void showEmployee() { handleMenuSelection(btnEmployee, "employee"); }
    @FXML private void showIngredient() { handleMenuSelection(btnIngredient, "ingredient"); }
    @FXML private void showPromotion() { handleMenuSelection(btnPromotion, "promotion"); }
    @FXML private void showHistory() { handleMenuSelection(btnHistory, "history"); }

    private void loadView(String viewName) {
        try {
            Parent view = FXMLLoader.load(getClass().getResource("/view/" + viewName + ".fxml"));
            mainPane.setCenter(view);
        } catch (Exception e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText("Lỗi: Không tìm thấy file " + viewName + ".fxml trong thư mục view");
            alert.show();
        }
    }

    @FXML
    private void logout() {
        authService.logout("127.0.0.1");
        try {
            Stage stage = (Stage) mainPane.getScene().getWindow();
            Parent root = FXMLLoader.load(getClass().getResource("/view/login.fxml"));
            stage.setScene(new Scene(root));
        } catch (Exception e) { e.printStackTrace(); }
    }
}