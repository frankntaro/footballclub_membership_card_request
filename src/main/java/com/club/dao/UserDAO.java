package com.club.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.club.model.User;

public class UserDAO {

    /**
     * Logic for checking if an email exists.
     */
    public User getUserByEmail(String email) {
        final String sql = "SELECT * FROM users WHERE email = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToUser(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Inserts a User and creates a linked membership record.
     */
    public boolean insertUser(User user) {
        final String userSql = "INSERT INTO users (full_name, dob, gender, phone, email, address, branch_id, password) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        final String membershipSql = "INSERT INTO memberships (user_id, membership_type, payment_status, branch_id) VALUES (?, 'Basic', 'Pending', ?)";
        
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false); 

            try (PreparedStatement stmt = conn.prepareStatement(userSql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, user.getFullName());
                stmt.setDate(2, user.getDob() != null ? Date.valueOf(user.getDob()) : null);
                stmt.setString(3, user.getGender());
                stmt.setString(4, user.getPhone());
                stmt.setString(5, user.getEmail());
                stmt.setString(6, user.getAddress());
                stmt.setInt(7, user.getBranchId());
                stmt.setString(8, user.getPassword());

                stmt.executeUpdate();

                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        int newUserId = rs.getInt(1);
                        try (PreparedStatement memStmt = conn.prepareStatement(membershipSql)) {
                            memStmt.setInt(1, newUserId);
                            memStmt.setInt(2, user.getBranchId());
                            memStmt.executeUpdate();
                        }
                    }
                }
            }
            conn.commit(); 
            return true;
        } catch (SQLException e) {
            if (conn != null) try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            e.printStackTrace();
            return false;
        } finally {
            closeConnection(conn);
        }
    }

    /**
     * Fetch a single user by email and password for Login.
     * Pulls amount and status from the LATEST payment record.
     */
    public User getUserByEmailAndPassword(String email, String password) {
        final String sql = "SELECT u.*, m.membership_type, " +
                           "COALESCE(p.status, 'Pending') AS p_status, " +
                           "COALESCE(p.amount, 0.0) AS p_amount " +
                           "FROM users u " +
                           "LEFT JOIN memberships m ON u.id = m.user_id " +
                           "LEFT JOIN payments p ON p.id = (SELECT id FROM payments WHERE user_id = u.id ORDER BY payment_date DESC LIMIT 1) " +
                           "WHERE u.email = ? AND u.password = ?";
                     
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, email);
            stmt.setString(2, password);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    User user = mapResultSetToUser(rs);
                    user.setMembershipType(rs.getString("membership_type"));
                    user.setPaymentStatus(rs.getString("p_status"));
                    user.setAmountPaid(rs.getDouble("p_amount"));
                    return user;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Fetches all users for the Admin Dashboard.
     * Joins with the latest payment entry in the payments table.
     */
    public List<User> getAllUsersWithStatus() {
        List<User> users = new ArrayList<>();
        final String sql = "SELECT u.*, m.membership_type, " +
                           "COALESCE(p.status, 'No Payment') AS p_status, " +
                           "COALESCE(p.amount, 0.0) AS p_amount " +
                           "FROM users u " +
                           "LEFT JOIN memberships m ON u.id = m.user_id " +
                           "LEFT JOIN payments p ON p.id = (SELECT id FROM payments WHERE user_id = u.id ORDER BY payment_date DESC LIMIT 1)";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                User user = mapResultSetToUser(rs);
                user.setMembershipType(rs.getString("membership_type"));
                user.setPaymentStatus(rs.getString("p_status"));
                user.setAmountPaid(rs.getDouble("p_amount")); 
                users.add(user);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return users;
    }

    /**
     * Updates payment status in the PAYMENTS table for the most recent transaction.
     */
    public boolean updatePaymentStatus(int userId, String status) {
        // We update the most recent payment record for this user
        final String sql = "UPDATE payments SET status = ? WHERE user_id = ? ORDER BY payment_date DESC LIMIT 1";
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

    /**
     * Helper: Maps the ResultSet to a User object.
     */
    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setFullName(rs.getString("full_name"));
        Date dobSql = rs.getDate("dob");
        if (dobSql != null) user.setDob(dobSql.toLocalDate());
        user.setGender(rs.getString("gender"));
        user.setPhone(rs.getString("phone"));
        user.setEmail(rs.getString("email"));
        user.setAddress(rs.getString("address"));
        user.setBranchId(rs.getInt("branch_id"));
        user.setPassword(rs.getString("password"));
        return user;
    }

    private void closeConnection(Connection conn) {
        if (conn != null) {
            try { 
                conn.setAutoCommit(true); 
                conn.close(); 
            } catch (SQLException e) { e.printStackTrace(); }
        }
    }
}