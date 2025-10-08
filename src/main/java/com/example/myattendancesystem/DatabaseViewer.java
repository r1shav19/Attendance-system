package com.example.myattendancesystem;

import com.example.myattendancesystem.database.DatabaseConnection;
import java.sql.*;

public class DatabaseViewer {
    public static void main(String[] args) {
        DatabaseConnection dbConnection = DatabaseConnection.getInstance();
        
        try (Connection conn = dbConnection.getConnection()) {
            System.out.println("=== STUDENT ATTENDANCE MANAGEMENT SYSTEM DATABASE ===\n");
            
            // Display Users table
            System.out.println("📋 USERS TABLE:");
            System.out.println("===============");
            displayUsersTable(conn);
            
            System.out.println("\n📊 ATTENDANCE TABLE:");
            System.out.println("====================");
            displayAttendanceTable(conn);
            
            System.out.println("\n📈 SUMMARY STATISTICS:");
            System.out.println("=====================");
            displaySummaryStats(conn);
            
        } catch (SQLException e) {
            System.err.println("Error accessing database: " + e.getMessage());
        }
    }
    
    private static void displayUsersTable(Connection conn) throws SQLException {
        String sql = "SELECT id, username, role, email, full_name, created_at FROM users ORDER BY role, full_name";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            System.out.printf("%-3s | %-12s | %-8s | %-25s | %-20s | %-19s%n", 
                "ID", "Username", "Role", "Email", "Full Name", "Created At");
            System.out.println("----|--------------|----------|---------------------------|----------------------|-------------------");
            
            while (rs.next()) {
                System.out.printf("%-3d | %-12s | %-8s | %-25s | %-20s | %-19s%n",
                    rs.getInt("id"),
                    rs.getString("username"),
                    rs.getString("role"),
                    rs.getString("email"),
                    rs.getString("full_name"),
                    rs.getTimestamp("created_at").toLocalDateTime().toString().substring(0, 19)
                );
            }
        }
    }
    
    private static void displayAttendanceTable(Connection conn) throws SQLException {
        String sql = """
            SELECT a.id, a.date, a.session, a.status, a.remarks, a.created_at,
                   u1.full_name as student_name, u2.full_name as teacher_name
            FROM attendance a
            JOIN users u1 ON a.student_id = u1.id
            JOIN users u2 ON a.teacher_id = u2.id
            ORDER BY a.date DESC, a.session
        """;
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            System.out.printf("%-3s | %-10s | %-15s | %-8s | %-20s | %-15s | %-15s | %-19s%n", 
                "ID", "Date", "Session", "Status", "Student", "Teacher", "Remarks", "Created At");
            System.out.println("----|------------|-----------------|----------|----------------------|-----------------|-----------------|-------------------");
            
            while (rs.next()) {
                System.out.printf("%-3d | %-10s | %-15s | %-8s | %-20s | %-15s | %-15s | %-19s%n",
                    rs.getInt("id"),
                    rs.getDate("date").toString(),
                    rs.getString("session"),
                    rs.getString("status"),
                    rs.getString("student_name"),
                    rs.getString("teacher_name"),
                    rs.getString("remarks") != null ? rs.getString("remarks") : "None",
                    rs.getTimestamp("created_at").toLocalDateTime().toString().substring(0, 19)
                );
            }
        }
    }
    
    private static void displaySummaryStats(Connection conn) throws SQLException {
        // Count users by role
        String userCountSql = "SELECT role, COUNT(*) as count FROM users GROUP BY role";
        try (PreparedStatement pstmt = conn.prepareStatement(userCountSql);
             ResultSet rs = pstmt.executeQuery()) {
            
            System.out.println("👥 User Count by Role:");
            while (rs.next()) {
                System.out.println("   " + rs.getString("role") + ": " + rs.getInt("count"));
            }
        }
        
        // Count attendance records
        String attendanceCountSql = "SELECT COUNT(*) as total FROM attendance";
        try (PreparedStatement pstmt = conn.prepareStatement(attendanceCountSql);
             ResultSet rs = pstmt.executeQuery()) {
            
            if (rs.next()) {
                System.out.println("\n📊 Total Attendance Records: " + rs.getInt("total"));
            }
        }
        
        // Count by status
        String statusCountSql = "SELECT status, COUNT(*) as count FROM attendance GROUP BY status";
        try (PreparedStatement pstmt = conn.prepareStatement(statusCountSql);
             ResultSet rs = pstmt.executeQuery()) {
            
            System.out.println("\n📈 Attendance by Status:");
            while (rs.next()) {
                System.out.println("   " + rs.getString("status") + ": " + rs.getInt("count"));
            }
        }
        
        // Recent activity
        String recentSql = """
            SELECT COUNT(*) as recent_count 
            FROM attendance 
            WHERE date >= date('now', '-7 days')
        """;
        try (PreparedStatement pstmt = conn.prepareStatement(recentSql);
             ResultSet rs = pstmt.executeQuery()) {
            
            if (rs.next()) {
                System.out.println("\n📅 Records in Last 7 Days: " + rs.getInt("recent_count"));
            }
        }
    }
}
