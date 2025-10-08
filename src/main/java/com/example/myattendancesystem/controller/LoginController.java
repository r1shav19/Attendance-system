package com.example.myattendancesystem.controller;

import com.example.myattendancesystem.service.AuthenticationService;
import com.example.myattendancesystem.model.User;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.io.IOException;

public class LoginController {
    @FXML
    private TextField usernameField;
    
    @FXML
    private PasswordField passwordField;
    
    @FXML
    private Button loginButton;
    
    private AuthenticationService authService;

    @FXML
    public void initialize() {
        authService = new AuthenticationService();
    }

    @FXML
    public void handleLogin(ActionEvent event) {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showAlert("Error", "Please enter both username and password.");
            return;
        }

        if (authService.login(username, password)) {
            User currentUser = authService.getCurrentUser();
            try {
                // Navigate to appropriate dashboard based on user role
                if (currentUser.getRole() == User.UserRole.TEACHER) {
                    switchToTeacherDashboard(event);
                } else {
                    switchToStudentDashboard(event);
                }
            } catch (IOException e) {
                showAlert("Error", "Failed to load dashboard: " + e.getMessage());
            }
        } else {
            showAlert("Login Failed", "Invalid username or password.");
            passwordField.clear();
        }
    }

    private void switchToTeacherDashboard(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/myattendancesystem/teacher-dashboard.fxml"));
        Parent root = loader.load();
        
        TeacherDashboardController controller = loader.getController();
        controller.setCurrentUser(authService.getCurrentUser());
        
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

    private void switchToStudentDashboard(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/myattendancesystem/student-dashboard.fxml"));
        Parent root = loader.load();
        
        StudentDashboardController controller = loader.getController();
        controller.setCurrentUser(authService.getCurrentUser());
        
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        Scene scene = new Scene(root, 900, 600);
        
        // Set application icon
        try {
            Image icon = new Image(getClass().getResourceAsStream("/app-icon.png"));
            stage.getIcons().add(icon);
        } catch (Exception e) {
            System.out.println("Could not load application icon: " + e.getMessage());
        }
        
        stage.setTitle("Student Dashboard - Attendance Management System");
        stage.setScene(scene);
        stage.show();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
