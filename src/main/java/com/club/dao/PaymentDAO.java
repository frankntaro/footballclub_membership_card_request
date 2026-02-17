package com.club.dao;

import com.club.model.Payment;
import java.sql.*;
import java.time.LocalDateTime;

public class PaymentDAO {

    // 1. Insert a new payment record
    public boolean insertPayment(Payment payment) {
        // Added payment_date to the SQL query
        String sql = "INSERT INTO payments (user_id, amount, payment_method, status, transaction_id, payment_date) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, payment.getUserId());
            stmt.setDouble(2, payment.getAmount());
            stmt.setString(3, payment.getPaymentMethod());
            stmt.setString(4, payment.getStatus());
            stmt.setString(5, payment.getTransactionId());
            // Sets current time as the payment date
            stmt.setTimestamp(6, Timestamp.valueOf(LocalDateTime.now()));
            
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 2. Update status within the payments table
    public boolean updatePaymentStatus(int paymentId, String status) {
        String sql = "UPDATE payments SET status=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status);
            stmt.setInt(2, paymentId);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Synchronizes the payment status with the memberships table.
     * This is called by PaymentService when a payment is successful.
     */
    public boolean syncMembershipPaymentStatus(int userId, String status) {
        // Updates the 'payment_status' for the user's current membership request
        String sql = "UPDATE memberships SET payment_status = ? WHERE user_id = ? AND status = 'Pending'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, status);
            stmt.setInt(2, userId);
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}