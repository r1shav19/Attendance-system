package com.example.myattendancesystem.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Attendance record model class
 */
public class AttendanceRecord {
    private int id;
    private int studentId;
    private int teacherId;
    private LocalDate date;
    private String session;
    private AttendanceStatus status;
    private String remarks;
    private LocalDateTime createdAt;
    
    // Additional fields for display purposes
    private String studentName;
    private String teacherName;

    public enum AttendanceStatus {
        PRESENT, ABSENT
    }

    public AttendanceRecord() {}

    public AttendanceRecord(int studentId, int teacherId, LocalDate date, String session, AttendanceStatus status) {
        this.studentId = studentId;
        this.teacherId = teacherId;
        this.date = date;
        this.session = session;
        this.status = status;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public int getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(int teacherId) {
        this.teacherId = teacherId;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getSession() {
        return session;
    }

    public void setSession(String session) {
        this.session = session;
    }

    public AttendanceStatus getStatus() {
        return status;
    }

    public void setStatus(AttendanceStatus status) {
        this.status = status;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public void setTeacherName(String teacherName) {
        this.teacherName = teacherName;
    }

    @Override
    public String toString() {
        return "AttendanceRecord{" +
                "id=" + id +
                ", studentId=" + studentId +
                ", teacherId=" + teacherId +
                ", date=" + date +
                ", session='" + session + '\'' +
                ", status=" + status +
                ", remarks='" + remarks + '\'' +
                '}';
    }
}
