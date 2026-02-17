package com.club.model;

import java.time.LocalDateTime;

public class Membership {
    private int id;
    private int userId;
    private int branchId;        // Added to match DAO and Controller logic
    private String membershipType; // Standard / Premium
    private String paymentStatus;  // Pending / Completed / Failed
    private String status;         // Pending / Active
    private LocalDateTime approvalDate;

    // Default constructor
    public Membership() {
    }

    // Constructor used by UserDashboardController
    public Membership(int userId, String membershipType) {
        this.userId = userId;
        this.membershipType = membershipType;
        this.paymentStatus = "Pending";
        this.status = "Pending";
    }

    // Getters and setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getBranchId() { return branchId; }
    public void setBranchId(int branchId) { this.branchId = branchId; }

    public String getMembershipType() { return membershipType; }
    public void setMembershipType(String membershipType) { this.membershipType = membershipType; }

    // Alias for getMembershipType if your DAO specifically looks for getType
    public String getType() { return membershipType; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getApprovalDate() { return approvalDate; }
    public void setApprovalDate(LocalDateTime approvalDate) { this.approvalDate = approvalDate; }

    @Override
    public String toString() {
        return "Membership{" +
                "id=" + id +
                ", userId=" + userId +
                ", type='" + membershipType + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}