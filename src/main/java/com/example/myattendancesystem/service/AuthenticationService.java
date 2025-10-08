package com.example.myattendancesystem.service;

import com.example.myattendancesystem.dao.UserDAO;
import com.example.myattendancesystem.model.User;

/**
 * Authentication service for user login and logout
 */
public class AuthenticationService {
    private final UserDAO userDAO;
    private User currentUser;

    public AuthenticationService() {
        this.userDAO = new UserDAO();
    }

    /**
     * Authenticate user with username and password
     * @param username the username
     * @param password the password
     * @return true if authentication successful, false otherwise
     */
    public boolean login(String username, String password) {
        if (username == null || username.trim().isEmpty() || 
            password == null || password.trim().isEmpty()) {
            return false;
        }

        User user = userDAO.authenticateUser(username.trim(), password);
        if (user != null) {
            this.currentUser = user;
            return true;
        }
        return false;
    }

    /**
     * Logout current user
     */
    public void logout() {
        this.currentUser = null;
    }

    /**
     * Get current logged-in user
     * @return current user or null if not logged in
     */
    public User getCurrentUser() {
        return currentUser;
    }

    /**
     * Check if user is logged in
     * @return true if user is logged in, false otherwise
     */
    public boolean isLoggedIn() {
        return currentUser != null;
    }

    /**
     * Check if current user is a teacher
     * @return true if current user is a teacher, false otherwise
     */
    public boolean isTeacher() {
        return currentUser != null && currentUser.getRole() == User.UserRole.TEACHER;
    }

    /**
     * Check if current user is a student
     * @return true if current user is a student, false otherwise
     */
    public boolean isStudent() {
        return currentUser != null && currentUser.getRole() == User.UserRole.STUDENT;
    }

    /**
     * Get current user's ID
     * @return user ID or -1 if not logged in
     */
    public int getCurrentUserId() {
        return currentUser != null ? currentUser.getId() : -1;
    }

    /**
     * Get current user's role
     * @return user role or null if not logged in
     */
    public User.UserRole getCurrentUserRole() {
        return currentUser != null ? currentUser.getRole() : null;
    }
}
