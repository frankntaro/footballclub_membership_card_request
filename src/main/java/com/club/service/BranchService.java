package com.club.service;

import com.club.dao.BranchDAO;
import com.club.model.Branch;
import java.util.List;

public class BranchService {

    private BranchDAO branchDAO = new BranchDAO();

    /**
     * Retrieves all available branches for selection in the UI.
     */
    public List<Branch> getAllBranches() {
        return branchDAO.getAllBranches();
    }

    /**
     * Finds a specific branch details by ID.
     */
    public Branch getBranchById(int id) {
        return branchDAO.getBranchById(id);
    }
}