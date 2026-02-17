package com.club.model;

public class Card {
    private int id;
    private String cardNumber;
    private String cardType;   // Standard, Premium
    private String status;     // Ready, Collected, Expired
    private String branchName; // Used for TableView display
    private int branchId;      // Used for Database operations
    private int userId;

    public Card() {}

    // Constructor for TableView display
    public Card(String cardNumber, String cardType, String status, String branchName) {
        this.cardNumber = cardNumber;
        this.cardType = cardType;
        this.status = status;
        this.branchName = branchName;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCardNumber() { return cardNumber; }
    public void setCardNumber(String cardNumber) { this.cardNumber = cardNumber; }

    public String getCardType() { return cardType; }
    public void setCardType(String cardType) { this.cardType = cardType; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getBranchName() { return branchName; }
    public void setBranchName(String branchName) { this.branchName = branchName; }

    public int getBranchId() { return branchId; }
    public void setBranchId(int branchId) { this.branchId = branchId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    @Override
    public String toString() {
        return "Card{" +
                "number='" + cardNumber + '\'' +
                ", type='" + cardType + '\'' +
                ", branch='" + branchName + '\'' +
                '}';
    }
}