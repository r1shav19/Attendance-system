package com.example.myattendancesystem.controller;

import com.example.myattendancesystem.model.User;
import com.example.myattendancesystem.service.UserProfileService;
import com.example.myattendancesystem.service.AttendanceService;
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
import javafx.stage.Stage;

import java.io.IOException;

public class ManageStudentsController {
    @FXML
    private Label welcomeLabel;
    
    @FXML
    private TextField usernameField;
    
    @FXML
    private TextField emailField;
    
    @FXML
    private TextField fullNameField;
    
    @FXML
    private PasswordField passwordField;
    
    @FXML
    private Button addStudentButton;
    
    @FXML
    private Button updateStudentButton;
    
    @FXML
    private Button deleteStudentButton;
    
    @FXML
    private Button backButton;
    
    @FXML
    private TableView<User> studentsTable;
    
    @FXML
    private TableColumn<User, String> usernameColumn;
    
    @FXML
    private TableColumn<User, String> fullNameColumn;
    
    @FXML
    private TableColumn<User, String> emailColumn;
    
    @FXML
    private TableColumn<User, String> roleColumn;

    private User currentUser;
    private UserProfileService profileService;
    private AttendanceService attendanceService;
    private ObservableList<User> studentsData;

    @FXML
    public void initialize() {
        profileService = new UserProfileService();
        attendanceService = new AttendanceService();
        studentsData = FXCollections.observableArrayList();
        
        // Initialize table columns
        usernameColumn.setCellValueFactory(new PropertyValueFactory<>("username"));
        fullNameColumn.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        roleColumn.setCellValueFactory(new PropertyValueFactory<>("role"));
        
        // Set table data
        studentsTable.setItems(studentsData);
        
        // Load initial data
        loadStudents();
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
        if (welcomeLabel != null) {
            welcomeLabel.setText("Manage Students - " + user.getFullName());
        }
    }

    @FXML
    public void handleAddStudent(ActionEvent event) {
        if (usernameField.getText().trim().isEmpty() || 
            fullNameField.getText().trim().isEmpty() || 
            passwordField.getText().trim().isEmpty()) {
            showAlert("Error", "Please fill in all required fields (Username, Full Name, Password).");
            return;
        }

        User newStudent = new User();
        newStudent.setUsername(usernameField.getText().trim());
        newStudent.setFullName(fullNameField.getText().trim());
        newStudent.setEmail(emailField.getText().trim());
        newStudent.setPassword(passwordField.getText().trim());
        newStudent.setRole(User.UserRole.STUDENT);

        // Validate profile data
        String validationMessage = profileService.validateProfile(newStudent);
        if (!validationMessage.isEmpty()) {
            showAlert("Validation Error", validationMessage);
            return;
        }

        // Validate password
        String passwordValidation = profileService.validatePassword(newStudent.getPassword());
        if (!passwordValidation.isEmpty()) {
            showAlert("Password Error", passwordValidation);
            return;
        }

        boolean success = profileService.createUser(newStudent);
        if (success) {
            showAlert("Success", "Student added successfully!");
            clearForm();
            loadStudents();
        } else {
            showAlert("Error", "Failed to add student. Username might already exist.");
        }
    }

    @FXML
    public void handleUpdateStudent(ActionEvent event) {
        User selectedStudent = studentsTable.getSelectionModel().getSelectedItem();
        if (selectedStudent == null) {
            showAlert("Error", "Please select a student to update.");
            return;
        }

        if (usernameField.getText().trim().isEmpty() || 
            fullNameField.getText().trim().isEmpty()) {
            showAlert("Error", "Please fill in Username and Full Name.");
            return;
        }

        // Update student information
        selectedStudent.setUsername(usernameField.getText().trim());
        selectedStudent.setFullName(fullNameField.getText().trim());
        selectedStudent.setEmail(emailField.getText().trim());

        // Validate profile data
        String validationMessage = profileService.validateProfile(selectedStudent);
        if (!validationMessage.isEmpty()) {
            showAlert("Validation Error", validationMessage);
            return;
        }

        boolean success = profileService.updateProfile(selectedStudent);
        if (success) {
            showAlert("Success", "Student updated successfully!");
            loadStudents();
        } else {
            showAlert("Error", "Failed to update student.");
        }
    }

    @FXML
    public void handleDeleteStudent(ActionEvent event) {
        User selectedStudent = studentsTable.getSelectionModel().getSelectedItem();
        if (selectedStudent == null) {
            showAlert("Error", "Please select a student to delete.");
            return;
        }

        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirm Delete");
        confirmAlert.setHeaderText("Delete Student");
        confirmAlert.setContentText("Are you sure you want to delete student: " + selectedStudent.getFullName() + "?");
        
        if (confirmAlert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            boolean success = profileService.deleteUser(selectedStudent.getId());
            if (success) {
                showAlert("Success", "Student deleted successfully!");
                loadStudents();
                clearForm();
            } else {
                showAlert("Error", "Failed to delete student.");
            }
        }
    }

    @FXML
    public void handleBack(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/myattendancesystem/teacher-dashboard.fxml"));
        Parent root = loader.load();
        
        TeacherDashboardController controller = loader.getController();
        controller.setCurrentUser(currentUser);
        
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        Scene scene = new Scene(root, 1000, 700);
        
        // Set application icon
        try {
            Image icon = new Image(getClass().getResourceAsStream("/app-icon.png"));
            stage.getIcons().add(icon);
        } catch (Exception e) {
            System.out.println("Could not load application icon: " + e.getMessage());
        }
        
        stage.setTitle("Teacher Dashboard - Attendance Management System");
        stage.setScene(scene);
        stage.show();
    }

    @FXML
    public void handleTableSelection() {
        User selectedStudent = studentsTable.getSelectionModel().getSelectedItem();
        if (selectedStudent != null) {
            // Populate form with selected student data
            usernameField.setText(selectedStudent.getUsername());
            fullNameField.setText(selectedStudent.getFullName());
            emailField.setText(selectedStudent.getEmail());
            passwordField.clear(); // Don't show password
        }
    }

    private void loadStudents() {
        studentsData.setAll(attendanceService.getAllStudents());
    }

    private void clearForm() {
        usernameField.clear();
        fullNameField.clear();
        emailField.clear();
        passwordField.clear();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
