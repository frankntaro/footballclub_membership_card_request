package com.club.controller;

import java.util.List;
import java.util.Random;

import com.club.model.Branch;
import com.club.model.Card;
import com.club.model.Membership;
import com.club.model.Payment;
import com.club.model.User;
import com.club.service.BranchService;
import com.club.service.CardService;
import com.club.service.MembershipService;
import com.club.service.PaymentService;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import javafx.util.StringConverter;

public class UserDashboardController {

    @FXML private ChoiceBox<String> membershipTypeChoice;
    @FXML private ChoiceBox<Branch> branchChoice;
    @FXML private Button requestMembershipBtn;
    @FXML private TextField amountField;
    @FXML private ChoiceBox<String> paymentMethodChoice;
    @FXML private Button payBtn;
    
    @FXML private TableView<Card> cardsTable;
    @FXML private TableColumn<Card, String> colCardNumber;
    @FXML private TableColumn<Card, String> colCardType;
    @FXML private TableColumn<Card, String> colStatus;
    @FXML private TableColumn<Card, String> colBranch;
    @FXML private Label statusLabel;

    private User user;
    private final MembershipService membershipService = new MembershipService();
    private final PaymentService paymentService = new PaymentService();
    private final CardService cardService = new CardService();
    private final BranchService branchService = new BranchService();

    @FXML
    public void initialize() {
        // 1. Setup Table Columns
        colCardNumber.setCellValueFactory(new PropertyValueFactory<>("cardNumber"));
        colCardType.setCellValueFactory(new PropertyValueFactory<>("cardType"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colBranch.setCellValueFactory(new PropertyValueFactory<>("branchName"));

        // 2. Setup Branch ChoiceBox to display names correctly
        branchChoice.setConverter(new StringConverter<Branch>() {
            @Override
            public String toString(Branch branch) {
                return (branch == null) ? "Select Branch" : branch.getName();
            }
            @Override
            public Branch fromString(String string) { return null; }
        });

        // 3. Set Action Listeners
        requestMembershipBtn.setOnAction(event -> handleMembershipRequest());
        payBtn.setOnAction(event -> handlePayment());
    }

    public void setUser(User user) {
        this.user = user;
        if (user != null) {
            loadBranches();
            loadCards();
            statusLabel.setText("Welcome, " + user.getFullName() + "!");
        }
    }

    private void loadBranches() {
        try {
            List<Branch> branches = branchService.getAllBranches();
            branchChoice.setItems(FXCollections.observableArrayList(branches));
        } catch (Exception e) {
            statusLabel.setText("Error loading branches.");
        }
    }

    private void loadCards() {
        try {
            List<Card> userCards = cardService.getCardsByUserId(user.getId());
            cardsTable.setItems(FXCollections.observableArrayList(userCards));
        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("Could not load membership cards.");
        }
    }

    private void handleMembershipRequest() {
        String type = membershipTypeChoice.getValue();
        Branch branch = branchChoice.getValue();

        if (type == null || branch == null) {
            updateStatus("Select membership type and branch!", true);
            return;
        }

        Membership membership = new Membership(user.getId(), type);
        membership.setBranchId(branch.getId()); 

        if (membershipService.requestMembership(membership)) {
            updateStatus("Request sent! Proceed to payment.", false);
        } else {
            updateStatus("Request failed!", true);
        }
    }

    private void handlePayment() {
        String method = paymentMethodChoice.getValue();
        String amountText = amountField.getText().trim();

        if (method == null || amountText.isEmpty()) {
            updateStatus("Enter amount and payment method!", true);
            return;
        }

        try {
            double amount = Double.parseDouble(amountText);
            String transactionId = "TXN" + (100000 + new Random().nextInt(900000));
            
            Payment payment = new Payment(user.getId(), amount, method, transactionId);
            
            if (paymentService.makePayment(payment)) {
                updateStatus("Payment successful! TXN ID: " + transactionId, false);
                amountField.clear();
                loadCards(); 
            } else {
                updateStatus("Payment failed!", true);
            }
        } catch (NumberFormatException e) {
            updateStatus("Invalid amount entered!", true);
        }
    }

    @FXML
    private void handleLogout() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/Login.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) cardsTable.getScene().getWindow();
            
            Scene scene = new Scene(root);
            // Apply CSS to login when returning
            String css = getClass().getResource("/css/style.css").toExternalForm();
            scene.getStylesheets().add(css);
            
            stage.setScene(scene);
            stage.setTitle("Club Login");
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void updateStatus(String message, boolean isError) {
        statusLabel.setStyle("-fx-text-fill: " + (isError ? "red;" : "green;"));
        statusLabel.setText(message);
    }
}