package com.example.myattendancesystem.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Database connection manager for SQLite database
 */
public class DatabaseConnection {
    private static final String DB_URL = "jdbc:sqlite:attendance_system.db";
    private static DatabaseConnection instance;
    private Connection connection;

    private DatabaseConnection() {
        try {
            connection = DriverManager.getConnection(DB_URL);
            createTables();
        } catch (SQLException e) {
            System.err.println("Error connecting to database: " + e.getMessage());
        }
    }

    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(DB_URL);
            }
        } catch (SQLException e) {
            System.err.println("Error getting database connection: " + e.getMessage());
        }
        return connection;
    }

    private void createTables() {
        try (Statement stmt = connection.createStatement()) {
            // Create users table
            String createUsersTable = """
                CREATE TABLE IF NOT EXISTS users (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    username VARCHAR(50) UNIQUE NOT NULL,
                    password VARCHAR(255) NOT NULL,
                    role VARCHAR(20) NOT NULL CHECK (role IN ('TEACHER', 'STUDENT')),
                    email VARCHAR(100),
                    full_name VARCHAR(100) NOT NULL,
                    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
                )
            """;

            // Create attendance table
            String createAttendanceTable = """
                CREATE TABLE IF NOT EXISTS attendance (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    student_id INTEGER NOT NULL,
                    teacher_id INTEGER NOT NULL,
                    date DATE NOT NULL,
                    session VARCHAR(50) NOT NULL,
                    status VARCHAR(20) NOT NULL CHECK (status IN ('PRESENT', 'ABSENT')),
                    remarks TEXT,
                    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (student_id) REFERENCES users (id),
                    FOREIGN KEY (teacher_id) REFERENCES users (id)
                )
            """;

            stmt.execute(createUsersTable);
            stmt.execute(createAttendanceTable);

            // Insert default admin user if not exists
            String insertAdmin = """
                INSERT OR IGNORE INTO users (username, password, role, email, full_name)
                VALUES ('admin', '1216985755', 'TEACHER', 'admin@school.com', 'Administrator')
            """;
            stmt.execute(insertAdmin);

            // Insert sample students
            String insertStudents = """
                INSERT OR IGNORE INTO users (username, password, role, email, full_name)
                VALUES 
                ('student1', '1216985755', 'STUDENT', 'student1@school.com', 'John Doe'),
                ('student2', '1216985755', 'STUDENT', 'student2@school.com', 'Jane Smith'),
                ('student3', '1216985755', 'STUDENT', 'student3@school.com', 'Bob Johnson'),
                ('teacher1', '1216985755', 'TEACHER', 'teacher1@school.com', 'Ms. Johnson'),
                ('student4', '1216985755', 'STUDENT', 'student4@school.com', 'Alice Brown'),
                ('student5', '1216985755', 'STUDENT', 'student5@school.com', 'Charlie Wilson')
            """;
            stmt.execute(insertStudents);

        } catch (SQLException e) {
            System.err.println("Error creating tables: " + e.getMessage());
        }
    }

    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            System.err.println("Error closing database connection: " + e.getMessage());
        }
    }
}
