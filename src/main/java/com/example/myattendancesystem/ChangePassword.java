package com.example.myattendancesystem;

import com.example.myattendancesystem.database.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class ChangePassword {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        DatabaseConnection dbConnection = DatabaseConnection.getInstance();
        
        try (Connection conn = dbConnection.getConnection()) {
            System.out.println("=== TEACHER PASSWORD CHANGE UTILITY ===\n");
            
            // Show current teachers
            showTeachers(conn);
            
            System.out.print("\nEnter teacher ID to change password: ");
            int teacherId = scanner.nextInt();
            scanner.nextLine(); // consume newline
            
            System.out.print("Enter new username: ");
            String newUsername = scanner.nextLine();
            
            System.out.print("Enter new password: ");
            String newPassword = scanner.nextLine();
            
            // Change credentials
            boolean success = changeTeacherCredentials(conn, teacherId, newUsername, newPassword);
            
            if (success) {
                System.out.println("✅ Teacher credentials updated successfully!");
                showTeachers(conn);
            } else {
                System.out.println("❌ Failed to update teacher credentials.");
            }
            
        } catch (SQLException e) {
            System.err.println("Error: " + e.getMessage());
        } finally {
            scanner.close();
        }
    }
    
    private static void showTeachers(Connection conn) throws SQLException {
        String sql = "SELECT id, username, role, full_name, email FROM users WHERE role = 'TEACHER'";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            System.out.println("Current Teachers:");
            System.out.println("ID | Username  | Full Name      | Email");
            System.out.println("---|-----------|----------------|------------------");
            
            while (rs.next()) {
                System.out.printf("%-2d | %-9s | %-14s | %s%n",
                    rs.getInt("id"),
                    rs.getString("username"),
                    rs.getString("full_name"),
                    rs.getString("email")
                );
            }
        }
    }
    
    private static boolean changeTeacherCredentials(Connection conn, int teacherId, 
                                                  String newUsername, String newPassword) throws SQLException {
        // Check if teacher exists
        String checkSql = "SELECT id FROM users WHERE id = ? AND role = 'TEACHER'";
        try (PreparedStatement pstmt = conn.prepareStatement(checkSql)) {
            pstmt.setInt(1, teacherId);
            ResultSet rs = pstmt.executeQuery();
            if (!rs.next()) {
                System.out.println("❌ Teacher with ID " + teacherId + " not found.");
                return false;
            }
        }
        
        // Update credentials
        String updateSql = "UPDATE users SET username = ?, password = ? WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(updateSql)) {
            pstmt.setString(1, newUsername);
            pstmt.setString(2, hashPassword(newPassword));
            pstmt.setInt(3, teacherId);
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        }
    }
    
    private static String hashPassword(String password) {
        // Simple hash for demo purposes - same as in UserDAO
        return String.valueOf(password.hashCode());
    }
}
