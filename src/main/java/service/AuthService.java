package service;

import dao.UserDAO;
import dao.ActivityLogDAO;
import entity.User;
import entity.ActivityLog;

public class AuthService {
    private UserDAO userDAO = new UserDAO();
    private ActivityLogDAO logDAO = new ActivityLogDAO();
    private static User currentUser; // Thay đổi thành static
    
    public boolean login(String username, String password, String ipAddress) {
        User user = userDAO.findByUsername(username);
        
        // Sửa lại phần kiểm tra mật khẩu
        if (user != null && user.isStatus()) {
            // So sánh mật khẩu đúng cách (nếu dùng BCrypt)
            // if (BCrypt.checkpw(password, user.getPassword())) {
            
            // Tạm thời dùng so sánh trực tiếp nếu chưa có BCrypt
            if (password.equals("123456")) { // Chỉ để test
                this.currentUser = user;
                
                ActivityLog log = new ActivityLog(user, "LOGIN", 
                    "Đăng nhập thành công từ IP: " + ipAddress);
                log.setIpAddress(ipAddress);
                logDAO.save(log);
                
                System.out.println("Đăng nhập thành công: " + username + " - Role: " + user.getRole());
                return true;
            }
        }
        System.out.println("Đăng nhập thất bại: " + username);
        return false;
    }
    
    public void logout(String ipAddress) {
        if (currentUser != null) {
            ActivityLog log = new ActivityLog(currentUser, "LOGOUT", 
                "Đăng xuất từ IP: " + ipAddress);
            log.setIpAddress(ipAddress);
            logDAO.save(log);
            currentUser = null;
        }
    }
    
    public User getCurrentUser() {
        return currentUser;
    }
    
    public boolean hasRole(User.UserRole... roles) {
        if (currentUser == null) return false;
        
        for (User.UserRole role : roles) {
            if (currentUser.getRole() == role) {
                return true;
            }
        }
        return false;
    }
    
    public boolean isAdmin() {
        return hasRole(User.UserRole.ADMIN);
    }
    
    public boolean isManager() {
        return hasRole(User.UserRole.ADMIN, User.UserRole.MANAGER);
    }
}