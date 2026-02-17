package com.club.dao;

import com.club.model.Card;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CardDAO {

    /**
     * Fetches all cards for a user and joins with the branches table 
     * to get the branch name for the UI.
     */
    public List<Card> getCardsByUserId(int userId) {
        List<Card> cards = new ArrayList<>();
        String sql = "SELECT c.*, b.name AS branch_name FROM cards c " +
                     "JOIN branches b ON c.branch_id = b.id " +
                     "WHERE c.user_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Card card = new Card();
                card.setId(rs.getInt("id"));
                card.setCardNumber(rs.getString("card_number"));
                card.setCardType(rs.getString("card_type"));
                card.setStatus(rs.getString("status"));
                card.setBranchName(rs.getString("branch_name")); 
                card.setUserId(rs.getInt("user_id"));
                cards.add(card);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return cards;
    }

    /**
     * Inserts a new card into the database.
     */
    public boolean insertCard(Card card, int branchId) {
        String sql = "INSERT INTO cards (card_number, card_type, status, user_id, branch_id) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, card.getCardNumber());
            stmt.setString(2, card.getCardType());
            stmt.setString(3, card.getStatus());
            stmt.setInt(4, card.getUserId());
            stmt.setInt(5, branchId);

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Helper: Checks if a random card number already exists in the system.
     */
    public boolean isCardNumberExists(String cardNumber) {
        String sql = "SELECT COUNT(*) FROM cards WHERE card_number = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, cardNumber);
            ResultSet rs = stmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Helper: Checks if the user already has a card for a specific branch.
     */
    public boolean userHasCardForBranch(int userId, int branchId) {
        String sql = "SELECT COUNT(*) FROM cards WHERE user_id = ? AND branch_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, branchId);
            ResultSet rs = stmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Updates card status to 'Collected'.
     */
    public boolean markCardAsCollected(int cardId, int adminId) {
        String sql = "UPDATE cards SET status = 'Collected' WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, cardId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}