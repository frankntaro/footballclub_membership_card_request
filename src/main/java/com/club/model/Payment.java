package com.club.model;

import java.time.LocalDateTime;

public class Payment {
    private int id;
    private int userId;
    private double amount;
    private String paymentMethod;
    private String status; // Pending / Completed / Failed
    private String transactionId;
    private LocalDateTime paymentDate; // Matches the DAO update

    // Default constructor
    public Payment() {}

    // Constructor used by UserDashboardController
    public Payment(int userId, double amount, String paymentMethod, String transactionId) {
        this.userId = userId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.transactionId = transactionId;
        this.status = "Pending";
        this.paymentDate = LocalDateTime.now();
    }

    // Getters and setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }

    public LocalDateTime getPaymentDate() { return paymentDate; }
    public void setPaymentDate(LocalDateTime paymentDate) { this.paymentDate = paymentDate; }

    @Override
    public String toString() {
        return "Payment{" +
                "id=" + id +
                ", amount=" + amount +
                ", status='" + status + '\'' +
                ", txnId='" + transactionId + '\'' +
                '}';
    }
}