package service;

import dao.UserDAO;
import model.User;
import util.PasswordUtil;
import util.SessionManager;
import java.sql.SQLException;

public class AuthService {
    private UserDAO userDAO;
    private SessionManager sessionManager;
    
    public AuthService() {
        this.userDAO = new UserDAO();
        this.sessionManager = SessionManager.getInstance();
    }
    
    public boolean login(String usernameOrEmail, String password) throws SQLException {
        if (usernameOrEmail == null || password == null) {
            return false;
        }
        
        String passwordHash = PasswordUtil.hashPassword(password);
        User user = userDAO.authenticate(usernameOrEmail, passwordHash);
        
        if (user != null) {
            sessionManager.login(user);
            return true;
        }
        
        return false;
    }
    
    public void logout() {
        sessionManager.logout();
    }
    
    public boolean register(String username, String email, String password, 
                           String fullName, String role) throws SQLException {
        if (!PasswordUtil.isValidPassword(password)) {
            throw new IllegalArgumentException("Mật khẩu phải có ít nhất 6 ký tự");
        }
        
        if (userDAO.findByUsername(username) != null) {
            throw new IllegalArgumentException("Tên đăng nhập đã tồn tại");
        }
        
        if (userDAO.findByEmail(email) != null) {
            throw new IllegalArgumentException("Email đã được sử dụng");
        }
        
        String passwordHash = PasswordUtil.hashPassword(password);
        User user = new User(username, email, passwordHash, fullName, role);
        
        return userDAO.create(user);
    }
    
    public boolean changePassword(int userId, String oldPassword, String newPassword) 
            throws SQLException {
        if (!PasswordUtil.isValidPassword(newPassword)) {
            throw new IllegalArgumentException("Mật khẩu mới phải có ít nhất 6 ký tự");
        }
        
        User currentUser = sessionManager.getCurrentUser();
        if (currentUser == null || currentUser.getId() != userId) {
            throw new IllegalArgumentException("Không có quyền thay đổi mật khẩu");
        }
        
        String oldPasswordHash = PasswordUtil.hashPassword(oldPassword);
        if (!oldPasswordHash.equals(currentUser.getPasswordHash())) {
            throw new IllegalArgumentException("Mật khẩu cũ không đúng");
        }
        
        String newPasswordHash = PasswordUtil.hashPassword(newPassword);
        return userDAO.updatePassword(userId, newPasswordHash);
    }
    
    public User getCurrentUser() {
        return sessionManager.getCurrentUser();
    }
    
    public boolean isLoggedIn() {
        return sessionManager.isLoggedIn();
    }
    
    public boolean isAdmin() {
        return sessionManager.isAdmin();
    }
}