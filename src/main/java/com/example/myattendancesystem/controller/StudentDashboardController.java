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

public class StudentDashboardController {
    @FXML
    private Label welcomeLabel;
    
    @FXML
    private Label totalRecordsLabel;
    
    @FXML
    private Label presentLabel;
    
    @FXML
    private Label absentLabel;
    
    @FXML
    private Label percentageLabel;
    
    @FXML
    private TableView<AttendanceRecord> attendanceTable;
    
    @FXML
    private TableColumn<AttendanceRecord, String> dateColumn;
    
    @FXML
    private TableColumn<AttendanceRecord, String> sessionColumn;
    
    @FXML
    private TableColumn<AttendanceRecord, String> statusColumn;
    
    @FXML
    private TableColumn<AttendanceRecord, String> remarksColumn;
    
    @FXML
    private Button refreshButton;
    
    @FXML
    private Button exportButton;
    
    @FXML
    private Button logoutButton;
    
    @FXML
    private Button profileButton;

    private User currentUser;
    private AttendanceService attendanceService;
    private ExportService exportService;
    private ObservableList<AttendanceRecord> attendanceData;

    @FXML
    public void initialize() {
        attendanceService = new AttendanceService();
        exportService = new ExportService();
        attendanceData = FXCollections.observableArrayList();
        
        // Initialize table columns
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("date"));
        sessionColumn.setCellValueFactory(new PropertyValueFactory<>("session"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        remarksColumn.setCellValueFactory(new PropertyValueFactory<>("remarks"));
        
        // Set table data
        attendanceTable.setItems(attendanceData);
        
        // Load initial data
        loadAttendanceRecords();
        updateSummary();
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
        if (welcomeLabel != null) {
            welcomeLabel.setText("Welcome, " + user.getFullName() + " (Student)");
        }
    }

    @FXML
    public void handleRefresh(ActionEvent event) {
        loadAttendanceRecords();
        updateSummary();
    }

    @FXML
    public void handleExport(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Export My Attendance Report");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Excel Files", "*.xlsx")
        );
        fileChooser.setInitialFileName("my_attendance_" + LocalDate.now() + ".xlsx");
        
        File file = fileChooser.showSaveDialog(((Node) event.getSource()).getScene().getWindow());
        if (file != null) {
            boolean success = exportService.exportStudentSummaryToExcel(
                currentUser.getId(),
                currentUser.getFullName(),
                attendanceData,
                file.getAbsolutePath()
            );
            
            if (success) {
                showAlert("Success", "Your attendance report exported successfully to: " + file.getName());
            } else {
                showAlert("Error", "Failed to export report. Please try again.");
            }
        }
    }

    @FXML
    public void handleProfile(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/myattendancesystem/profile.fxml"));
        Parent root = loader.load();
        
        ProfileController controller = loader.getController();
        controller.setCurrentUser(currentUser);
        
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        Scene scene = new Scene(root, 600, 500);
        
        // Set application icon
        try {
            Image icon = new Image(getClass().getResourceAsStream("/app-icon.png"));
            stage.getIcons().add(icon);
        } catch (Exception e) {
            System.out.println("Could not load application icon: " + e.getMessage());
        }
        
        stage.setTitle("Profile - " + currentUser.getFullName());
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

    private void loadAttendanceRecords() {
        List<AttendanceRecord> records = attendanceService.getStudentAttendance(currentUser.getId());
        attendanceData.clear();
        attendanceData.addAll(records);
    }

    private void updateSummary() {
        double[] summary = attendanceService.getAttendanceSummary(currentUser.getId());
        
        totalRecordsLabel.setText(String.format("%.0f", summary[0]));
        presentLabel.setText(String.format("%.0f", summary[1]));
        absentLabel.setText(String.format("%.0f", summary[2]));
        percentageLabel.setText(String.format("%.1f%%", summary[3]));
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
