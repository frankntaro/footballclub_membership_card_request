package com.club.controller;

import com.club.dao.AdminDAO;
import com.club.dao.UserDAO;
import com.club.model.Admin;
import com.club.model.User;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginController {

    @FXML private TextField usernameField; // This acts as the Email field
    @FXML private PasswordField passwordField;
    @FXML private ChoiceBox<String> roleChoiceBox;
    @FXML private Button loginButton;
    @FXML private Button registerButton;
    @FXML private Label statusLabel;

    private UserDAO userDAO = new UserDAO();
    private AdminDAO adminDAO = new AdminDAO();

    @FXML
    public void initialize() {
        roleChoiceBox.setItems(FXCollections.observableArrayList("User", "Admin"));
        roleChoiceBox.setValue("User"); 

        loginButton.setOnAction(event -> handleLogin());
        registerButton.setOnAction(event -> handleRegister());
    }

    private void handleLogin() {
        String inputIdentifier = usernameField.getText().trim();
        String password = passwordField.getText().trim();
        String role = roleChoiceBox.getValue();

        if (inputIdentifier.isEmpty() || password.isEmpty()) {
            showError("Fields cannot be empty!");
            return;
        }

        try {
            if ("Admin".equals(role)) {
                // AdminDAO typically uses username
                Admin admin = adminDAO.getAdminByUsernameAndPassword(inputIdentifier, password);
                if (admin != null) {
                    openAdminDashboard(admin);
                } else {
                    showError("Invalid admin credentials!");
                }
            } else { 
                // FIXED: Changed method name to match UserDAO.java
                User user = userDAO.getUserByEmailAndPassword(inputIdentifier, password);
                if (user != null) {
                    openUserDashboard(user);
                } else {
                    showError("Invalid user credentials!");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            showError("Database Connection Error!");
        }
    }

    private void handleRegister() {
        switchScene("/fxml/UserRegister.fxml", "User Registration", false);
    }

    private void openUserDashboard(User user) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/UserDashboard.fxml"));
            Parent root = loader.load();
            
            // Note: Ensure UserDashboardController exists and has setUser()
            UserDashboardController controller = loader.getController();
            controller.setUser(user);
            
            showNewStage(root, "User Dashboard", true);
        } catch(Exception e) {
            e.printStackTrace();
            showError("Error loading User Dashboard!");
        }
    }

    private void openAdminDashboard(Admin admin) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/AdminDashboard.fxml"));
            Parent root = loader.load();
            
            AdminDashboardController controller = loader.getController();
            controller.setAdmin(admin);
            
            showNewStage(root, "Admin Dashboard", true);
        } catch(Exception e) {
            e.printStackTrace();
            showError("Error loading Admin Dashboard!");
        }
    }

    private void showError(String message) {
        statusLabel.setStyle("-fx-text-fill: red;");
        statusLabel.setText(message);
    }

    private void switchScene(String fxmlPath, String title, boolean closeCurrent) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(fxmlPath));
            showNewStage(root, title, closeCurrent);
        } catch (Exception e) {
            e.printStackTrace();
            showError("UI Error: Cannot load " + title);
        }
    }

    private void showNewStage(Parent root, String title, boolean closeCurrent) {
        Stage stage = new Stage();
        Scene scene = new Scene(root);
        
        try {
            String css = getClass().getResource("/css/style.css").toExternalForm();
            scene.getStylesheets().add(css);
        } catch (Exception e) {
            System.out.println("Style sheet not found.");
        }

        stage.setScene(scene);
        stage.setTitle(title);
        stage.show();

        if (closeCurrent) {
            closeCurrentWindow();
        }
    }

    private void closeCurrentWindow() {
        if (loginButton.getScene() != null) {
            Stage currentStage = (Stage) loginButton.getScene().getWindow();
            currentStage.close();
        }
    }
}