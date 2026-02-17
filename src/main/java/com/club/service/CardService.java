package com.club.service;

import java.util.List;
import java.util.Random;
import com.club.dao.CardDAO;
import com.club.model.Card;

public class CardService {

    private CardDAO cardDAO = new CardDAO();

    /**
     * Fetch all cards associated with a specific user.
     */
    public List<Card> getCardsByUserId(int userId) {
        if (userId <= 0) return null;
        return cardDAO.getCardsByUserId(userId);
    }

    /**
     * Generates a card for the user.
     * Includes a check to prevent duplicate cards for the same branch.
     */
    public boolean generateCard(int userId, String cardType, int branchId) {
        // 1. Validation: Don't generate a card if the user already has one for this branch
        if (cardDAO.userHasCardForBranch(userId, branchId)) {
            System.out.println("User already has a card for this branch.");
            return false;
        }

        // 2. Generate unique 10-digit number
        String cardNumber = generateCardNumber();
        
        // 3. Prepare Card Object
        Card card = new Card();
        card.setUserId(userId);
        card.setCardType(cardType);
        card.setCardNumber(cardNumber);
        card.setStatus("Ready"); 
        
        return cardDAO.insertCard(card, branchId);
    }

    /**
     * Mark card as collected/printed by user (Admin Action)
     */
    public boolean collectCard(int cardId, int adminId) {
        if (cardId <= 0 || adminId <= 0) return false;
        return cardDAO.markCardAsCollected(cardId, adminId);
    }

    /**
     * Generates a unique random 10-digit card number.
     * We use a while loop to ensure the generated number isn't already in the DB.
     */
    private String generateCardNumber() {
        Random random = new Random();
        String newNumber;
        boolean exists;
        
        do {
            long number = 1000000000L + (long)(random.nextDouble() * 8999999999L);
            newNumber = String.valueOf(number);
            exists = cardDAO.isCardNumberExists(newNumber); // Check DB for collision
        } while (exists);
        
        return newNumber;
    }
}