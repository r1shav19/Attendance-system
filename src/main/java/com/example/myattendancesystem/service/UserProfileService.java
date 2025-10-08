package com.example.myattendancesystem.service;

import com.example.myattendancesystem.dao.UserDAO;
import com.example.myattendancesystem.model.User;

/**
 * User profile management service
 */
public class UserProfileService {
    private final UserDAO userDAO;

    public UserProfileService() {
        this.userDAO = new UserDAO();
    }

    /**
     * Update user profile information
     * @param user the user with updated information
     * @return true if successful, false otherwise
     */
    public boolean updateProfile(User user) {
        if (user == null || user.getId() <= 0) {
            return false;
        }

        // Validate required fields
        if (user.getUsername() == null || user.getUsername().trim().isEmpty() ||
            user.getFullName() == null || user.getFullName().trim().isEmpty()) {
            return false;
        }

        return userDAO.updateUser(user);
    }

    /**
     * Update user password
     * @param userId the user ID
     * @param newPassword the new password
     * @return true if successful, false otherwise
     */
    public boolean updatePassword(int userId, String newPassword) {
        if (userId <= 0 || newPassword == null || newPassword.trim().isEmpty()) {
            return false;
        }

        // Password validation
        if (newPassword.length() < 6) {
            return false; // Password too short
        }

        return userDAO.updatePassword(userId, newPassword.trim());
    }

    /**
     * Get user profile by ID
     * @param userId the user ID
     * @return user profile or null if not found
     */
    public User getUserProfile(int userId) {
        if (userId <= 0) {
            return null;
        }
        return userDAO.getUserById(userId);
    }

    /**
     * Create a new user
     * @param user the user to create
     * @return true if successful, false otherwise
     */
    public boolean createUser(User user) {
        if (user == null) {
            return false;
        }

        // Validate required fields
        if (user.getUsername() == null || user.getUsername().trim().isEmpty() ||
            user.getPassword() == null || user.getPassword().trim().isEmpty() ||
            user.getFullName() == null || user.getFullName().trim().isEmpty() ||
            user.getRole() == null) {
            return false;
        }

        // Password validation
        if (user.getPassword().length() < 6) {
            return false; // Password too short
        }

        return userDAO.createUser(user);
    }

    /**
     * Delete a user by ID
     * @param userId the user ID
     * @return true if successful, false otherwise
     */
    public boolean deleteUser(int userId) {
        if (userId <= 0) {
            return false;
        }
        return userDAO.deleteUser(userId);
    }

    /**
     * Validate user profile data
     * @param user the user to validate
     * @return validation message, empty if valid
     */
    public String validateProfile(User user) {
        if (user == null) {
            return "User cannot be null";
        }

        if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
            return "Username is required";
        }

        if (user.getFullName() == null || user.getFullName().trim().isEmpty()) {
            return "Full name is required";
        }

        if (user.getEmail() != null && !user.getEmail().trim().isEmpty()) {
            if (!isValidEmail(user.getEmail())) {
                return "Invalid email format";
            }
        }

        return ""; // Valid
    }

    /**
     * Validate password
     * @param password the password to validate
     * @return validation message, empty if valid
     */
    public String validatePassword(String password) {
        if (password == null || password.trim().isEmpty()) {
            return "Password is required";
        }

        if (password.length() < 6) {
            return "Password must be at least 6 characters long";
        }

        if (password.length() > 50) {
            return "Password must be less than 50 characters";
        }

        return ""; // Valid
    }

    /**
     * Check if email format is valid
     * @param email the email to validate
     * @return true if valid, false otherwise
     */
    private boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        
        String emailRegex = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
        return email.matches(emailRegex);
    }
}
