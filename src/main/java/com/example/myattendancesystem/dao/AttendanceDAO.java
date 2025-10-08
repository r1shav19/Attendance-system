package com.example.myattendancesystem.dao;

import com.example.myattendancesystem.database.DatabaseConnection;
import com.example.myattendancesystem.model.AttendanceRecord;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Attendance operations
 */
public class AttendanceDAO {
    private final DatabaseConnection dbConnection;

    public AttendanceDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    public boolean markAttendance(AttendanceRecord record) {
        String sql = "INSERT INTO attendance (student_id, teacher_id, date, session, status, remarks) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, record.getStudentId());
            pstmt.setInt(2, record.getTeacherId());
            pstmt.setDate(3, Date.valueOf(record.getDate()));
            pstmt.setString(4, record.getSession());
            pstmt.setString(5, record.getStatus().toString());
            pstmt.setString(6, record.getRemarks());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error marking attendance: " + e.getMessage());
            return false;
        }
    }

    public boolean updateAttendance(AttendanceRecord record) {
        String sql = "UPDATE attendance SET status = ?, remarks = ? WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, record.getStatus().toString());
            pstmt.setString(2, record.getRemarks());
            pstmt.setInt(3, record.getId());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating attendance: " + e.getMessage());
            return false;
        }
    }

    public List<AttendanceRecord> getAttendanceByStudent(int studentId) {
        String sql = """
            SELECT a.*, u1.full_name as student_name, u2.full_name as teacher_name
            FROM attendance a
            JOIN users u1 ON a.student_id = u1.id
            JOIN users u2 ON a.teacher_id = u2.id
            WHERE a.student_id = ?
            ORDER BY a.date DESC, a.session
        """;
        
        List<AttendanceRecord> records = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, studentId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                records.add(mapResultSetToAttendanceRecord(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting attendance by student: " + e.getMessage());
        }
        return records;
    }

    public List<AttendanceRecord> getAllAttendanceRecords() {
        String sql = """
            SELECT a.*, u1.full_name as student_name, u2.full_name as teacher_name
            FROM attendance a
            JOIN users u1 ON a.student_id = u1.id
            JOIN users u2 ON a.teacher_id = u2.id
            ORDER BY a.date DESC, a.session
        """;
        
        List<AttendanceRecord> records = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                records.add(mapResultSetToAttendanceRecord(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting all attendance records: " + e.getMessage());
        }
        return records;
    }

    public List<AttendanceRecord> getAttendanceByDateRange(LocalDate startDate, LocalDate endDate) {
        String sql = """
            SELECT a.*, u1.full_name as student_name, u2.full_name as teacher_name
            FROM attendance a
            JOIN users u1 ON a.student_id = u1.id
            JOIN users u2 ON a.teacher_id = u2.id
            WHERE a.date BETWEEN ? AND ?
            ORDER BY a.date DESC, a.session
        """;
        
        List<AttendanceRecord> records = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setDate(1, Date.valueOf(startDate));
            pstmt.setDate(2, Date.valueOf(endDate));
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                records.add(mapResultSetToAttendanceRecord(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting attendance by date range: " + e.getMessage());
        }
        return records;
    }

    public AttendanceRecord getAttendanceById(int id) {
        String sql = """
            SELECT a.*, u1.full_name as student_name, u2.full_name as teacher_name
            FROM attendance a
            JOIN users u1 ON a.student_id = u1.id
            JOIN users u2 ON a.teacher_id = u2.id
            WHERE a.id = ?
        """;
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToAttendanceRecord(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error getting attendance by ID: " + e.getMessage());
        }
        return null;
    }

    public boolean deleteAttendance(int id) {
        String sql = "DELETE FROM attendance WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting attendance: " + e.getMessage());
            return false;
        }
    }

    private AttendanceRecord mapResultSetToAttendanceRecord(ResultSet rs) throws SQLException {
        AttendanceRecord record = new AttendanceRecord();
        record.setId(rs.getInt("id"));
        record.setStudentId(rs.getInt("student_id"));
        record.setTeacherId(rs.getInt("teacher_id"));
        record.setDate(rs.getDate("date").toLocalDate());
        record.setSession(rs.getString("session"));
        record.setStatus(AttendanceRecord.AttendanceStatus.valueOf(rs.getString("status")));
        record.setRemarks(rs.getString("remarks"));
        record.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        record.setStudentName(rs.getString("student_name"));
        record.setTeacherName(rs.getString("teacher_name"));
        return record;
    }
}
