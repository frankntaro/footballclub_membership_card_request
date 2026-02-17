package com.club.controller;

import java.io.IOException;
import java.util.List;

import com.club.dao.UserDAO;
import com.club.model.Admin;
import com.club.model.User;
import com.club.service.CardService;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

public class AdminDashboardController {

    @FXML private TableView<User> usersTable;
    @FXML private TableColumn<User, Integer> colUserId;
    @FXML private TableColumn<User, String> colUserName;
    @FXML private TableColumn<User, String> colEmail;
    @FXML private TableColumn<User, String> colMembershipStatus;
    @FXML private TableColumn<User, String> colPaymentStatus;
    @FXML private TableColumn<User, Double> colAmountPaid;

    @FXML private Label selectedUserLabel;
    @FXML private Label selectedAmountLabel;
    @FXML private Label statusLabel;

    @FXML private Button verifyPaymentBtn, generateCardBtn;

    private UserDAO userDAO = new UserDAO();
    private CardService cardService = new CardService();
    private Admin currentAdmin;

    @FXML
    public void initialize() {
        usersTable.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);
        // Link TableColumns to User.java fields
        colUserId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colUserName.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colMembershipStatus.setCellValueFactory(new PropertyValueFactory<>("membershipType"));
        colPaymentStatus.setCellValueFactory(new PropertyValueFactory<>("paymentStatus"));
        colAmountPaid.setCellValueFactory(new PropertyValueFactory<>("amountPaid"));

        // Update Labels on selection
        usersTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                selectedUserLabel.setText(newSelection.getFullName());
                selectedAmountLabel.setText("$" + String.format("%.2f", newSelection.getAmountPaid()));
            } else {
                selectedUserLabel.setText("None");
                selectedAmountLabel.setText("$0.00");
            }
        });

        loadUserData();
    }

    public void setAdmin(Admin admin) {
        this.currentAdmin = admin;
        statusLabel.setText("Admin: " + admin.getUsername());
    }

    @FXML
    private void loadUserData() {
        try {
            List<User> users = userDAO.getAllUsersWithStatus();
            usersTable.setItems(FXCollections.observableArrayList(users));
            usersTable.refresh();
        } catch (Exception e) {
            statusLabel.setText("Error loading data.");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleVerifyPayment() {
        User selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setText("Please select a user first.");
            return;
        }

        if (userDAO.updatePaymentStatus(selected.getId(), "Verified")) {
            statusLabel.setText("Verified " + selected.getFullName());
            loadUserData(); 
        }
    }

    @FXML
    private void handleGenerateCard() {
        User selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected != null && "Verified".equals(selected.getPaymentStatus())) {
            boolean success = cardService.generateCard(selected.getId(), selected.getMembershipType(), selected.getBranchId());
            statusLabel.setText(success ? "Card Generated!" : "Card for this user has already been generated.");
            if (success) loadUserData();
        } else {
            statusLabel.setText("User must be verified first.");
        }
    }

    @FXML
    private void handleLogout() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/fxml/Login.fxml"));
            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.show();
            ((Stage) usersTable.getScene().getWindow()).close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}