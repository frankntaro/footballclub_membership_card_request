package com.club.model;

import java.time.LocalDate;

public class User {
    private int id;
    private String fullName;
    private LocalDate dob;
    private String gender;
    private String phone;
    private String email;
    private String address;
    private int branchId;
    private String password;

    // Helper fields for Dashboard Display (Fetched via JOIN from 'memberships' table)
    private String membershipType;
    private String paymentStatus;
    private double amountPaid; // NEW FIELD: To store the money paid for verification

    // Default constructor
    public User() {
    }

    // Full constructor
    public User(String fullName, LocalDate dob, String gender, String phone, String email, String address, int branchId, String password) {
        this.fullName = fullName;
        this.dob = dob;
        this.gender = gender;
        this.phone = phone;
        this.email = email;
        this.address = address;
        this.branchId = branchId;
        this.password = password;
    }

    // Constructor with only email
    public User(String email) {
        this.email = email;
    }

    // Standard Getters and setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public LocalDate getDob() { return dob; }
    public void setDob(LocalDate dob) { this.dob = dob; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public int getBranchId() { return branchId; }
    public void setBranchId(int branchId) { this.branchId = branchId; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    // Helper Getters and Setters for TableView PropertyValueFactory
    public String getMembershipType() { return membershipType; }
    public void setMembershipType(String membershipType) { this.membershipType = membershipType; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    // NEW Getter and Setter for Amount
    public double getAmountPaid() { return amountPaid; }
    public void setAmountPaid(double amountPaid) { this.amountPaid = amountPaid; }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", fullName='" + fullName + '\'' +
                ", email='" + email + '\'' +
                ", membership='" + membershipType + '\'' +
                ", payment='" + paymentStatus + '\'' +
                ", amount='" + amountPaid + '\'' +
                '}';
    }
}