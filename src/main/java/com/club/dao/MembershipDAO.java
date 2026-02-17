package com.club.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;

import com.club.model.Membership;

public class MembershipDAO {

    // 1. Insert new request (Updated 'status' to 'payment_status')
    public boolean requestMembership(Membership membership) {
        // Changed 'status' to 'payment_status' to match your DB schema
        String sql = "INSERT INTO memberships (user_id, membership_type, branch_id, payment_status) VALUES (?, ?, ?, 'Pending')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, membership.getUserId());
            stmt.setString(2, membership.getMembershipType());
            stmt.setInt(3, membership.getBranchId()); 
            
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 2. Check for existing active/pending requests
    public boolean hasExistingRequest(int userId) {
        // Changed 'status' to 'payment_status'
        String sql = "SELECT COUNT(*) FROM memberships WHERE user_id = ? AND payment_status IN ('Pending', 'Active')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // 3. Activate membership (Admin approval)
    public boolean activateMembership(int membershipId, int adminId) {
        // Changed 'status' to 'payment_status'
        String sql = "UPDATE memberships SET payment_status='Active', approved_by_admin=?, approval_date=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, adminId);
            stmt.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setInt(3, membershipId);
            
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}