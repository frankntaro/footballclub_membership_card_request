package com.club.service;

import com.club.dao.UserDAO;
import com.club.model.User;

public class RegistrationService {

    private UserDAO userDAO = new UserDAO();

    /**
     * Orchestrates the registration process: validation, duplicate check, and persistence.
     */
    public boolean registerUser(User user) {
        // 1. Basic Validation
        if (isInvalid(user)) {
            System.err.println("Registration failed: Missing or invalid fields.");
            return false;
        }

        // 2. Email Format Check (Simple Regex)
        if (!user.getEmail().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            System.err.println("Registration failed: Invalid email format.");
            return false;
        }

        // 3. Business Rule: Prevent duplicate accounts
        // We use the getUserByEmail method we added to UserDAO
        if (userDAO.getUserByEmail(user.getEmail()) != null) {
            System.err.println("Registration failed: Email " + user.getEmail() + " is already registered.");
            return false;
        }

        // 4. Data Integrity: Branch Check
        if (user.getBranchId() <= 0) {
            System.err.println("Registration failed: Please select a valid club branch.");
            return false;
        }

        // 5. Persistence: Transactional Insert
        // This will create both the User record and the Membership record (Pending)
        boolean isSaved = userDAO.insertUser(user);
        
        if (isSaved) {
            System.out.println("Registration successful for: " + user.getEmail());
        } else {
            System.err.println("Registration failed: A database error occurred during insertion.");
        }

        return isSaved;
    }

    /**
     * Helper method to keep the main logic clean
     */
    private boolean isInvalid(User user) {
        return user == null || 
               user.getFullName() == null || user.getFullName().trim().isEmpty() ||
               user.getEmail() == null || user.getEmail().trim().isEmpty() ||
               user.getPassword() == null || user.getPassword().isEmpty();
    }
}