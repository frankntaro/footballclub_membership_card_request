package com.club.controller;

import com.club.model.Branch;
import com.club.model.User;
import com.club.service.BranchService;
import com.club.service.RegistrationService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.util.List;

public class UserRegisterController {

    @FXML private TextField fullNameField, phoneField, emailField, addressField;
    @FXML private ChoiceBox<Branch> branchChoice; 
    @FXML private DatePicker dobPicker;
    @FXML private ChoiceBox<String> genderChoice;
    @FXML private PasswordField passwordField;
    @FXML private Label statusLabel;
    @FXML private Button registerButton;

    private RegistrationService registrationService = new RegistrationService();
    private BranchService branchService = new BranchService();

    @FXML
    public void initialize() {
        // 1. Initialize Gender choices
        genderChoice.setItems(FXCollections.observableArrayList("Male", "Female", "Other"));

        // 2. Load real branches from Database
        loadBranches();

        // 3. Setup Branch ChoiceBox display converter
        branchChoice.setConverter(new StringConverter<Branch>() {
            @Override
            public String toString(Branch branch) {
                return (branch == null) ? "Select Branch" : branch.getName();
            }
            @Override
            public Branch fromString(String string) { return null; }
        });
        
        // Optional: Trigger registration on Enter key in password field
        passwordField.setOnAction(event -> handleRegister());
    }

    private void loadBranches() {
        try {
            List<Branch> branches = branchService.getAllBranches();
            if (branches != null && !branches.isEmpty()) {
                branchChoice.setItems(FXCollections.observableArrayList(branches));
            } else {
                showError("No branches found in the system.");
            }
        } catch (Exception e) {
            showError("Could not load branches.");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleRegister() {
        try {
            if (isInputInvalid()) {
                showError("All fields marked * are required.");
                return;
            }

            // Construct User Model
            User newUser = new User();
            newUser.setFullName(fullNameField.getText().trim());
            newUser.setDob(dobPicker.getValue());
            newUser.setGender(genderChoice.getValue());
            newUser.setPhone(phoneField.getText().trim());
            newUser.setEmail(emailField.getText().trim());
            newUser.setAddress(addressField.getText().trim());
            newUser.setBranchId(branchChoice.getValue().getId());
            newUser.setPassword(passwordField.getText());

            // RegistrationService performs duplicate checks and DB insertion
            boolean success = registrationService.registerUser(newUser);

            if (success) {
                showSuccessAlert();
                handleCancel(); // Close registration window
            } else {
                // The service likely failed due to a duplicate email
                showError("Registration failed. Check if email is already in use.");
            }

        } catch (Exception e) {
            e.printStackTrace();
            showError("System Error: Check your database connection.");
        }
    }

    private boolean isInputInvalid() {
        return fullNameField.getText().trim().isEmpty() || 
               emailField.getText().trim().isEmpty() || 
               dobPicker.getValue() == null || 
               branchChoice.getValue() == null ||
               genderChoice.getValue() == null ||
               passwordField.getText().isEmpty();
    }

    private void showSuccessAlert() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Account Created");
        alert.setHeaderText("Registration Successful!");
        alert.setContentText("Your membership is currently 'Pending'. Please login to pay your fee and get verified by an Admin.");
        alert.showAndWait();
    }

    private void showError(String message) {
        statusLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
        statusLabel.setText(message);
    }

    @FXML
    private void handleCancel() {
        Stage stage = (Stage) fullNameField.getScene().getWindow();
        stage.close();
    }
}