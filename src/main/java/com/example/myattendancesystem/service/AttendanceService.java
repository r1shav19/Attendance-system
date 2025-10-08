package com.example.myattendancesystem.service;

import com.example.myattendancesystem.dao.AttendanceDAO;
import com.example.myattendancesystem.dao.UserDAO;
import com.example.myattendancesystem.model.AttendanceRecord;
import com.example.myattendancesystem.model.User;

import java.time.LocalDate;
import java.util.List;

/**
 * Attendance management service
 */
public class AttendanceService {
    private final AttendanceDAO attendanceDAO;
    private final UserDAO userDAO;

    public AttendanceService() {
        this.attendanceDAO = new AttendanceDAO();
        this.userDAO = new UserDAO();
    }

    /**
     * Mark attendance for a student
     * @param studentId the student ID
     * @param teacherId the teacher ID
     * @param date the date
     * @param session the session name
     * @param status the attendance status
     * @param remarks optional remarks
     * @return true if successful, false otherwise
     */
    public boolean markAttendance(int studentId, int teacherId, LocalDate date, 
                                 String session, AttendanceRecord.AttendanceStatus status, 
                                 String remarks) {
        if (studentId <= 0 || teacherId <= 0 || date == null || 
            session == null || session.trim().isEmpty() || status == null) {
            return false;
        }

        AttendanceRecord record = new AttendanceRecord(studentId, teacherId, date, 
                                                     session.trim(), status);
        record.setRemarks(remarks);
        
        return attendanceDAO.markAttendance(record);
    }

    /**
     * Update existing attendance record
     * @param recordId the attendance record ID
     * @param status the new status
     * @param remarks the new remarks
     * @return true if successful, false otherwise
     */
    public boolean updateAttendance(int recordId, AttendanceRecord.AttendanceStatus status, 
                                  String remarks) {
        if (recordId <= 0 || status == null) {
            return false;
        }

        AttendanceRecord record = new AttendanceRecord();
        record.setId(recordId);
        record.setStatus(status);
        record.setRemarks(remarks);
        
        return attendanceDAO.updateAttendance(record);
    }

    /**
     * Get attendance records for a specific student
     * @param studentId the student ID
     * @return list of attendance records
     */
    public List<AttendanceRecord> getStudentAttendance(int studentId) {
        if (studentId <= 0) {
            return List.of();
        }
        return attendanceDAO.getAttendanceByStudent(studentId);
    }

    /**
     * Get all attendance records (for teachers)
     * @return list of all attendance records
     */
    public List<AttendanceRecord> getAllAttendanceRecords() {
        return attendanceDAO.getAllAttendanceRecords();
    }

    /**
     * Get attendance records within a date range
     * @param startDate the start date
     * @param endDate the end date
     * @return list of attendance records
     */
    public List<AttendanceRecord> getAttendanceByDateRange(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null || startDate.isAfter(endDate)) {
            return List.of();
        }
        return attendanceDAO.getAttendanceByDateRange(startDate, endDate);
    }

    /**
     * Get a specific attendance record by ID
     * @param recordId the record ID
     * @return attendance record or null if not found
     */
    public AttendanceRecord getAttendanceById(int recordId) {
        if (recordId <= 0) {
            return null;
        }
        return attendanceDAO.getAttendanceById(recordId);
    }

    /**
     * Delete an attendance record
     * @param recordId the record ID
     * @return true if successful, false otherwise
     */
    public boolean deleteAttendance(int recordId) {
        if (recordId <= 0) {
            return false;
        }
        return attendanceDAO.deleteAttendance(recordId);
    }

    /**
     * Get all students
     * @return list of all students
     */
    public List<User> getAllStudents() {
        return userDAO.getAllStudents();
    }

    /**
     * Get student by ID
     * @param studentId the student ID
     * @return student or null if not found
     */
    public User getStudentById(int studentId) {
        if (studentId <= 0) {
            return null;
        }
        return userDAO.getUserById(studentId);
    }

    /**
     * Calculate attendance percentage for a student
     * @param studentId the student ID
     * @return attendance percentage (0.0 to 100.0)
     */
    public double calculateAttendancePercentage(int studentId) {
        List<AttendanceRecord> records = getStudentAttendance(studentId);
        if (records.isEmpty()) {
            return 0.0;
        }

        long presentCount = records.stream()
                .mapToLong(r -> r.getStatus() == AttendanceRecord.AttendanceStatus.PRESENT ? 1 : 0)
                .sum();

        return (double) presentCount / records.size() * 100.0;
    }

    /**
     * Get attendance summary for a student
     * @param studentId the student ID
     * @return array with [total, present, absent, percentage]
     */
    public double[] getAttendanceSummary(int studentId) {
        List<AttendanceRecord> records = getStudentAttendance(studentId);
        if (records.isEmpty()) {
            return new double[]{0, 0, 0, 0};
        }

        long total = records.size();
        long present = records.stream()
                .mapToLong(r -> r.getStatus() == AttendanceRecord.AttendanceStatus.PRESENT ? 1 : 0)
                .sum();
        long absent = total - present;
        double percentage = (double) present / total * 100.0;

        return new double[]{total, present, absent, percentage};
    }
}
