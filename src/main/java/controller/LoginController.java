package controller;

import entity.User;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import service.AuthService;

public class LoginController {
    
    @FXML 
    private TextField usernameField;
    @FXML 
    private PasswordField passwordField;
    @FXML 
    private Button loginButton;
    @FXML 
    private Label messageLabel;
    
    private AuthService authService = new AuthService();
    
    @FXML
    private void initialize() {
        loginButton.setOnAction(e -> handleLogin());
        usernameField.setOnAction(e -> passwordField.requestFocus());
        passwordField.setOnAction(e -> handleLogin());
    }
    
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        
        if (username.isEmpty() || password.isEmpty()) {
            messageLabel.setText("Vui lòng nhập đầy đủ thông tin!");
            return;
        }
        
        String ipAddress = "127.0.0.1";
        
        if (authService.login(username, password, ipAddress)) {
            try {
                User currentUser = authService.getCurrentUser();
                System.out.println("=== ĐĂNG NHẬP THÀNH CÔNG ===");
                System.out.println("Username: " + currentUser.getUsername());
                System.out.println("Vai trò: " + currentUser.getRole());
                
                Stage stage = (Stage) loginButton.getScene().getWindow();
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/main.fxml"));
                Parent root = loader.load();
                
                stage.setScene(new Scene(root, 1024, 768));
                stage.setTitle("Phần mềm quản lý quán Cafe - " + currentUser.getFullName());
                stage.setMaximized(true);
                
            } catch (Exception e) {
                e.printStackTrace();
                messageLabel.setText("Lỗi: " + e.getMessage());
            }
        } else {
            messageLabel.setText("Sai tên đăng nhập hoặc mật khẩu!");
            passwordField.clear();
        }
    }
}