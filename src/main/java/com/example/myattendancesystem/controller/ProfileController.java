package com.example.myattendancesystem.controller;

import com.example.myattendancesystem.model.User;
import com.example.myattendancesystem.service.UserProfileService;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.io.IOException;

public class ProfileController {
    @FXML
    private TextField usernameField;
    
    @FXML
    private TextField emailField;
    
    @FXML
    private TextField fullNameField;
    
    @FXML
    private Label roleLabel;
    
    @FXML
    private PasswordField currentPasswordField;
    
    @FXML
    private PasswordField newPasswordField;
    
    @FXML
    private PasswordField confirmPasswordField;
    
    @FXML
    private Button updateProfileButton;
    
    @FXML
    private Button updatePasswordButton;
    
    @FXML
    private Button backButton;

    private User currentUser;
    private UserProfileService profileService;

    @FXML
    public void initialize() {
        profileService = new UserProfileService();
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
        loadUserData();
    }

    @FXML
    public void handleUpdateProfile(ActionEvent event) {
        if (usernameField.getText().trim().isEmpty() || fullNameField.getText().trim().isEmpty()) {
            showAlert("Error", "Username and Full Name are required.");
            return;
        }

        // Create updated user object
        User updatedUser = new User();
        updatedUser.setId(currentUser.getId());
        updatedUser.setUsername(usernameField.getText().trim());
        updatedUser.setEmail(emailField.getText().trim());
        updatedUser.setFullName(fullNameField.getText().trim());
        updatedUser.setRole(currentUser.getRole());

        // Validate profile data
        String validationMessage = profileService.validateProfile(updatedUser);
        if (!validationMessage.isEmpty()) {
            showAlert("Validation Error", validationMessage);
            return;
        }

        boolean success = profileService.updateProfile(updatedUser);
        if (success) {
            // Update current user data
            currentUser.setUsername(updatedUser.getUsername());
            currentUser.setEmail(updatedUser.getEmail());
            currentUser.setFullName(updatedUser.getFullName());
            
            showAlert("Success", "Profile updated successfully!");
        } else {
            showAlert("Error", "Failed to update profile. Please try again.");
        }
    }

    @FXML
    public void handleUpdatePassword(ActionEvent event) {
        String currentPassword = currentPasswordField.getText();
        String newPassword = newPasswordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        if (currentPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
            showAlert("Error", "All password fields are required.");
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            showAlert("Error", "New password and confirmation do not match.");
            return;
        }

        // Validate new password
        String validationMessage = profileService.validatePassword(newPassword);
        if (!validationMessage.isEmpty()) {
            showAlert("Validation Error", validationMessage);
            return;
        }

        // Note: In a real application, you would verify the current password here
        // For this demo, we'll skip current password verification
        boolean success = profileService.updatePassword(currentUser.getId(), newPassword);
        if (success) {
            showAlert("Success", "Password updated successfully!");
            clearPasswordFields();
        } else {
            showAlert("Error", "Failed to update password. Please try again.");
        }
    }

    @FXML
    public void handleBack(ActionEvent event) throws IOException {
        // Navigate back to appropriate dashboard
        String fxmlFile = (currentUser.getRole() == User.UserRole.TEACHER) 
            ? "/com/example/myattendancesystem/teacher-dashboard.fxml"
            : "/com/example/myattendancesystem/student-dashboard.fxml";
            
        FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlFile));
        Parent root = loader.load();
        
        if (currentUser.getRole() == User.UserRole.TEACHER) {
            TeacherDashboardController controller = loader.getController();
            controller.setCurrentUser(currentUser);
        } else {
            StudentDashboardController controller = loader.getController();
            controller.setCurrentUser(currentUser);
        }
        
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        Scene scene = new Scene(root, 
            currentUser.getRole() == User.UserRole.TEACHER ? 1000 : 900,
            currentUser.getRole() == User.UserRole.TEACHER ? 700 : 600);
        
        // Set application icon
        try {
            Image icon = new Image(getClass().getResourceAsStream("/app-icon.png"));
            stage.getIcons().add(icon);
        } catch (Exception e) {
            System.out.println("Could not load application icon: " + e.getMessage());
        }
        
        stage.setTitle((currentUser.getRole() == User.UserRole.TEACHER ? "Teacher" : "Student") + 
                      " Dashboard - Attendance Management System");
        stage.setScene(scene);
        stage.show();
    }

    private void loadUserData() {
        if (currentUser != null) {
            usernameField.setText(currentUser.getUsername());
            emailField.setText(currentUser.getEmail());
            fullNameField.setText(currentUser.getFullName());
            roleLabel.setText("Role: " + currentUser.getRole().toString());
        }
    }

    private void clearPasswordFields() {
        currentPasswordField.clear();
        newPasswordField.clear();
        confirmPasswordField.clear();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
