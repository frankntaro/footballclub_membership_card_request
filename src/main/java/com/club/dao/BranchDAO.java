package com.club.dao;

import com.club.model.Branch;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BranchDAO {

    /**
     * Retrieves all club branches from the database.
     */
    public List<Branch> getAllBranches() {
        List<Branch> branches = new ArrayList<>();
        String sql = "SELECT * FROM branches";
        
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                // Using the constructor: Branch(id, name, location)
                Branch branch = new Branch(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("location")
                );
                branches.add(branch);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return branches;
    }

    /**
     * Retrieves a single branch by its ID.
     */
    public Branch getBranchById(int id) {
        String sql = "SELECT * FROM branches WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return new Branch(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("location")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}