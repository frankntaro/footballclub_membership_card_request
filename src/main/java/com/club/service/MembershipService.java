package com.club.service;

import com.club.dao.MembershipDAO;
import com.club.model.Membership;

public class MembershipService {

    private MembershipDAO membershipDAO = new MembershipDAO();

    /**
     * Request new membership with validation.
     */
    public boolean requestMembership(Membership membership) {
        // 1. Validation: Ensure user doesn't already have a pending or active membership
        // This prevents duplicate requests that clutter the admin's dashboard.
        if (membershipDAO.hasExistingRequest(membership.getUserId())) {
            System.out.println("User already has a pending or active membership.");
            return false;
        }

        // 2. Business Logic: Ensure membership type is valid
        if (membership.getType() == null || membership.getType().isEmpty()) {
            return false;
        }

        return membershipDAO.requestMembership(membership);
    }

    /**
     * Activate membership after payment verification by admin.
     * This usually happens in the AdminDashboard flow.
     */
    public boolean activateMembership(int membershipId, int adminId) {
        // Validation: Ensure the IDs are positive numbers
        if (membershipId <= 0 || adminId <= 0) {
            return false;
        }
        
        return membershipDAO.activateMembership(membershipId, adminId);
    }
}