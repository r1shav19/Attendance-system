# Student Attendance Management System

A comprehensive JavaFX-based attendance management system for educational institutions, built with Java 17 and SQLite database.

## Features

###  Authentication Module
- Secure login for teachers and students
- Password hashing using BCrypt
- Role-based access control

### Attendance Management Module
- Teachers can mark attendance for students
- Support for different sessions (Morning, Afternoon, etc.)
- Update and delete attendance records
- View attendance history

###  User Profile Module
- Update personal information
- Change passwords
- Profile validation

### Export Module
- Export attendance reports to Excel format
- Student-specific attendance summaries
- Comprehensive reporting features

### User Interface
- Modern JavaFX GUI
- Responsive design
- Intuitive navigation
- Role-specific dashboards

## Technology Stack

- **Java 17** - Programming language
- **JavaFX 21** - GUI framework
- **SQLite** - Database
- **Apache POI** - Excel export functionality
- **BCrypt** - Password hashing
- **Maven** - Build tool

## Project Structure

```
src/main/java/com/example/myattendancesystem/
├── controller/          # JavaFX controllers
│   ├── LoginController.java
│   ├── TeacherDashboardController.java
│   ├── StudentDashboardController.java
│   └── ProfileController.java
├── model/              # Data models
│   ├── User.java
│   └── AttendanceRecord.java
├── service/            # Business logic
│   ├── AuthenticationService.java
│   ├── AttendanceService.java
│   ├── UserProfileService.java
│   └── ExportService.java
├── dao/                # Data Access Objects
│   ├── UserDAO.java
│   └── AttendanceDAO.java
├── database/           # Database management
│   └── DatabaseConnection.java
└── Main.java          # Application entry point
```

## Getting Started

### Prerequisites
- Java 17 or higher
- Maven 3.6 or higher

### Installation

1. Clone the repository:
```bash
git clone <repository-url>
cd myattendancesystem
```

2. Build the project:
```bash
mvn clean compile
```

3. Run the application:
```bash
mvn javafx:run
```

### Default Login Credentials

**Teacher Account:**
- Username: `admin`
- Password: `password`

**Student Accounts:**
- Username: `student1`, Password: `password`
- Username: `student2`, Password: `password`
- Username: `student3`, Password: `password`

## Usage

### For Teachers
1. Login with teacher credentials
2. Mark attendance for students
3. View all attendance records
4. Update or delete attendance records
5. Export reports to Excel
6. Manage student profiles

### For Students
1. Login with student credentials
2. View personal attendance history
3. Check attendance percentage
4. Export personal attendance report
5. Update profile information

## Database Schema

### Users Table
- `id` - Primary key
- `username` - Unique username
- `password` - Hashed password
- `role` - TEACHER or STUDENT
- `email` - Email address
- `full_name` - Full name
- `created_at` - Creation timestamp

### Attendance Table
- `id` - Primary key
- `student_id` - Foreign key to users table
- `teacher_id` - Foreign key to users table
- `date` - Attendance date
- `session` - Session name
- `status` - PRESENT or ABSENT
- `remarks` - Optional remarks
- `created_at` - Creation timestamp

## Features Overview

### Use Cases Implemented
1. **User Login** - Secure authentication for both user types
2. **Mark Attendance** - Teachers can mark student attendance
3. **View Attendance Records** - Both teachers and students can view records
4. **Update Attendance** - Teachers can modify attendance records
5. **Export Reports** - Generate Excel reports for analysis
6. **Profile Management** - Users can update their information
7. **Logout** - Secure session termination

### Security Features
- Password hashing with BCrypt
- Input validation
- SQL injection prevention
- Role-based access control

### Export Capabilities
- Complete attendance reports
- Student-specific summaries
- Excel format with formatting
- Date range filtering

## Development

### Building
```bash
mvn clean package
```

### Testing
```bash
mvn test
```

### Dependencies
All dependencies are managed through Maven and defined in `pom.xml`:
- JavaFX Controls and FXML
- SQLite JDBC Driver
- Apache POI for Excel export
- BCrypt for password hashing




## Future Enhancements

- Network-enabled APIs for multi-user support
- Email notifications
- Mobile app integration
- Advanced reporting features
- Bulk attendance operations
- Integration with school management systems
