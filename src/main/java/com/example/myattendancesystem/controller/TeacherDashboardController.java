package com.example.myattendancesystem.controller;

import com.example.myattendancesystem.model.AttendanceRecord;
import com.example.myattendancesystem.model.User;
import com.example.myattendancesystem.service.AttendanceService;
import com.example.myattendancesystem.service.ExportService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

public class TeacherDashboardController {
    @FXML
    private Label welcomeLabel;
    
    @FXML
    private ComboBox<User> studentComboBox;
    
    @FXML
    private DatePicker datePicker;
    
    @FXML
    private TextField sessionField;
    
    @FXML
    private ComboBox<AttendanceRecord.AttendanceStatus> statusComboBox;
    
    @FXML
    private TextArea remarksArea;
    
    @FXML
    private TableView<AttendanceRecord> attendanceTable;
    
    @FXML
    private TableColumn<AttendanceRecord, String> studentNameColumn;
    
    @FXML
    private TableColumn<AttendanceRecord, String> dateColumn;
    
    @FXML
    private TableColumn<AttendanceRecord, String> sessionColumn;
    
    @FXML
    private TableColumn<AttendanceRecord, String> statusColumn;
    
    @FXML
    private TableColumn<AttendanceRecord, String> remarksColumn;
    
    @FXML
    private Button markAttendanceButton;
    
    @FXML
    private Button refreshButton;
    
    @FXML
    private Button exportButton;
    
    @FXML
    private Button logoutButton;
    
    @FXML
    private Button updateButton;
    
    @FXML
    private Button deleteButton;
    
    @FXML
    private Button manageStudentsButton;

    private User currentUser;
    private AttendanceService attendanceService;
    private ExportService exportService;
    private ObservableList<AttendanceRecord> attendanceData;

    @FXML
    public void initialize() {
        attendanceService = new AttendanceService();
        exportService = new ExportService();
        attendanceData = FXCollections.observableArrayList();
        
        // Initialize date picker with today's date
        datePicker.setValue(LocalDate.now());
        
        // Initialize status combo box
        statusComboBox.setItems(FXCollections.observableArrayList(
            AttendanceRecord.AttendanceStatus.PRESENT,
            AttendanceRecord.AttendanceStatus.ABSENT
        ));
        statusComboBox.setValue(AttendanceRecord.AttendanceStatus.PRESENT);
        
        // Initialize table columns
        studentNameColumn.setCellValueFactory(new PropertyValueFactory<>("studentName"));
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("date"));
        sessionColumn.setCellValueFactory(new PropertyValueFactory<>("session"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        remarksColumn.setCellValueFactory(new PropertyValueFactory<>("remarks"));
        
        // Set table data
        attendanceTable.setItems(attendanceData);
        
        // Load initial data
        loadStudents();
        loadAttendanceRecords();
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
        if (welcomeLabel != null) {
            welcomeLabel.setText("Welcome, " + user.getFullName() + " (Teacher)");
        }
    }

    @FXML
    public void handleMarkAttendance(ActionEvent event) {
        if (studentComboBox.getValue() == null) {
            showAlert("Error", "Please select a student.");
            return;
        }
        
        if (datePicker.getValue() == null) {
            showAlert("Error", "Please select a date.");
            return;
        }
        
        if (sessionField.getText().trim().isEmpty()) {
            showAlert("Error", "Please enter a session name.");
            return;
        }
        
        if (statusComboBox.getValue() == null) {
            showAlert("Error", "Please select attendance status.");
            return;
        }

        boolean success = attendanceService.markAttendance(
            studentComboBox.getValue().getId(),
            currentUser.getId(),
            datePicker.getValue(),
            sessionField.getText().trim(),
            statusComboBox.getValue(),
            remarksArea.getText().trim()
        );

        if (success) {
            showAlert("Success", "Attendance marked successfully!");
            clearForm();
            loadAttendanceRecords();
        } else {
            showAlert("Error", "Failed to mark attendance. Please try again.");
        }
    }

    @FXML
    public void handleUpdateAttendance(ActionEvent event) {
        AttendanceRecord selectedRecord = attendanceTable.getSelectionModel().getSelectedItem();
        if (selectedRecord == null) {
            showAlert("Error", "Please select a record to update.");
            return;
        }

        if (statusComboBox.getValue() == null) {
            showAlert("Error", "Please select attendance status.");
            return;
        }

        boolean success = attendanceService.updateAttendance(
            selectedRecord.getId(),
            statusComboBox.getValue(),
            remarksArea.getText().trim()
        );

        if (success) {
            showAlert("Success", "Attendance updated successfully!");
            loadAttendanceRecords();
        } else {
            showAlert("Error", "Failed to update attendance. Please try again.");
        }
    }

    @FXML
    public void handleDeleteAttendance(ActionEvent event) {
        AttendanceRecord selectedRecord = attendanceTable.getSelectionModel().getSelectedItem();
        if (selectedRecord == null) {
            showAlert("Error", "Please select a record to delete.");
            return;
        }

        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirm Delete");
        confirmAlert.setHeaderText("Delete Attendance Record");
        confirmAlert.setContentText("Are you sure you want to delete this attendance record?");
        
        if (confirmAlert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            boolean success = attendanceService.deleteAttendance(selectedRecord.getId());
            if (success) {
                showAlert("Success", "Attendance record deleted successfully!");
                loadAttendanceRecords();
            } else {
                showAlert("Error", "Failed to delete attendance record. Please try again.");
            }
        }
    }

    @FXML
    public void handleRefresh(ActionEvent event) {
        loadAttendanceRecords();
    }

    @FXML
    public void handleExport(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Export Attendance Report");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Excel Files", "*.xlsx")
        );
        fileChooser.setInitialFileName("attendance_report_" + LocalDate.now() + ".xlsx");
        
        File file = fileChooser.showSaveDialog(((Node) event.getSource()).getScene().getWindow());
        if (file != null) {
            boolean success = exportService.exportAttendanceToExcel(
                attendanceData,
                file.getAbsolutePath(),
                "Attendance Report - " + LocalDate.now()
            );
            
            if (success) {
                showAlert("Success", "Report exported successfully to: " + file.getName());
            } else {
                showAlert("Error", "Failed to export report. Please try again.");
            }
        }
    }

    @FXML
    public void handleManageStudents(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/myattendancesystem/manage-students.fxml"));
        Parent root = loader.load();
        
        ManageStudentsController controller = loader.getController();
        controller.setCurrentUser(currentUser);
        
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        Scene scene = new Scene(root, 800, 600);
        
        // Set application icon
        try {
            Image icon = new Image(getClass().getResourceAsStream("/app-icon.png"));
            stage.getIcons().add(icon);
        } catch (Exception e) {
            System.out.println("Could not load application icon: " + e.getMessage());
        }
        
        stage.setTitle("Manage Students - Attendance Management System");
        stage.setScene(scene);
        stage.show();
    }

    @FXML
    public void handleLogout(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/myattendancesystem/login.fxml"));
        Parent root = loader.load();
        
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        Scene scene = new Scene(root, 800, 600);
        
        // Set application icon
        try {
            Image icon = new Image(getClass().getResourceAsStream("/app-icon.png"));
            stage.getIcons().add(icon);
        } catch (Exception e) {
            System.out.println("Could not load application icon: " + e.getMessage());
        }
        
        stage.setTitle("Student Attendance Management System");
        stage.setScene(scene);
        stage.show();
    }

    @FXML
    public void handleTableSelection() {
        AttendanceRecord selectedRecord = attendanceTable.getSelectionModel().getSelectedItem();
        if (selectedRecord != null) {
            // Populate form with selected record data for editing
            studentComboBox.setValue(findStudentById(selectedRecord.getStudentId()));
            datePicker.setValue(selectedRecord.getDate());
            sessionField.setText(selectedRecord.getSession());
            statusComboBox.setValue(selectedRecord.getStatus());
            remarksArea.setText(selectedRecord.getRemarks());
        }
    }

    private void loadStudents() {
        List<User> students = attendanceService.getAllStudents();
        studentComboBox.setItems(FXCollections.observableArrayList(students));
    }

    private void loadAttendanceRecords() {
        List<AttendanceRecord> records = attendanceService.getAllAttendanceRecords();
        attendanceData.clear();
        attendanceData.addAll(records);
    }

    private void clearForm() {
        studentComboBox.setValue(null);
        datePicker.setValue(LocalDate.now());
        sessionField.clear();
        statusComboBox.setValue(AttendanceRecord.AttendanceStatus.PRESENT);
        remarksArea.clear();
    }

    private User findStudentById(int studentId) {
        return studentComboBox.getItems().stream()
            .filter(student -> student.getId() == studentId)
            .findFirst()
            .orElse(null);
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
