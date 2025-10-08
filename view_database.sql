-- Student Attendance Management System Database Queries
-- Run these queries to view the data in your SQLite database

-- 1. View all users
SELECT 'USERS TABLE' as Table_Name;
SELECT id, username, role, email, full_name, created_at 
FROM users 
ORDER BY role, full_name;

-- 2. View all attendance records with student and teacher names
SELECT 'ATTENDANCE TABLE' as Table_Name;
SELECT 
    a.id,
    a.date,
    a.session,
    a.status,
    a.remarks,
    u1.full_name as student_name,
    u2.full_name as teacher_name,
    a.created_at
FROM attendance a
JOIN users u1 ON a.student_id = u1.id
JOIN users u2 ON a.teacher_id = u2.id
ORDER BY a.date DESC, a.session;

-- 3. Summary statistics
SELECT 'SUMMARY STATISTICS' as Table_Name;

-- User count by role
SELECT 'User Count by Role:' as Description;
SELECT role, COUNT(*) as count 
FROM users 
GROUP BY role;

-- Total attendance records
SELECT 'Total Attendance Records:' as Description;
SELECT COUNT(*) as total_records FROM attendance;

-- Attendance by status
SELECT 'Attendance by Status:' as Description;
SELECT status, COUNT(*) as count 
FROM attendance 
GROUP BY status;

-- Recent activity (last 7 days)
SELECT 'Records in Last 7 Days:' as Description;
SELECT COUNT(*) as recent_count 
FROM attendance 
WHERE date >= date('now', '-7 days');

-- 4. Sample queries for specific data
SELECT 'SAMPLE QUERIES' as Table_Name;

-- All students
SELECT 'All Students:' as Description;
SELECT id, username, full_name, email 
FROM users 
WHERE role = 'STUDENT' 
ORDER BY full_name;

-- All teachers
SELECT 'All Teachers:' as Description;
SELECT id, username, full_name, email 
FROM users 
WHERE role = 'TEACHER' 
ORDER BY full_name;

-- Attendance for a specific student (replace 2 with actual student ID)
SELECT 'Attendance for Student ID 2:' as Description;
SELECT 
    a.date,
    a.session,
    a.status,
    a.remarks,
    u2.full_name as teacher_name
FROM attendance a
JOIN users u2 ON a.teacher_id = u2.id
WHERE a.student_id = 2
ORDER BY a.date DESC;
