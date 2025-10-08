package com.example.myattendancesystem;

import com.example.myattendancesystem.database.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * Utility class to add new users to the database
 */
public class AddUser {
    public static void main(String[] args) {
        DatabaseConnection dbConnection = DatabaseConnection.getInstance();
        
        // Add new users here
        addUser("teacher1", "password123", "TEACHER", "teacher1@school.com", "Ms. Johnson");
        addUser("student4", "password123", "STUDENT", "student4@school.com", "Alice Brown");
        addUser("student5", "password123", "STUDENT", "student5@school.com", "Charlie Wilson");
        
        System.out.println("Users added successfully!");
    }
    
    private static void addUser(String username, String password, String role, String email, String fullName) {
        String sql = "INSERT OR IGNORE INTO users (username, password, role, email, full_name) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            // Simple password hashing (same as used in the system)
            String hashedPassword = String.valueOf(password.hashCode());
            
            pstmt.setString(1, username);
            pstmt.setString(2, hashedPassword);
            pstmt.setString(3, role);
            pstmt.setString(4, email);
            pstmt.setString(5, fullName);
            
            int result = pstmt.executeUpdate();
            if (result > 0) {
                System.out.println("Added user: " + username + " (" + role + ")");
            } else {
                System.out.println("User " + username + " already exists");
            }
            
        } catch (SQLException e) {
            System.err.println("Error adding user " + username + ": " + e.getMessage());
        }
    }
}
