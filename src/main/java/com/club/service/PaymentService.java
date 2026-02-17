package com.club.service;

import com.club.dao.PaymentDAO;
import com.club.dao.MembershipDAO;
import com.club.model.Payment;

public class PaymentService {

    private PaymentDAO paymentDAO = new PaymentDAO();
    private MembershipDAO membershipDAO = new MembershipDAO();

    /**
     * Records a new payment.
     * In a real app, this is where you'd call a Stripe or PayPal API.
     */
    public boolean makePayment(Payment payment) {
        // Validation: Ensure amount is positive
        if (payment.getAmount() <= 0) {
            System.out.println("Invalid payment amount.");
            return false;
        }
        
        // Validation: Ensure transaction ID is present
        if (payment.getTransactionId() == null || payment.getTransactionId().isEmpty()) {
            return false;
        }

        return paymentDAO.insertPayment(payment);
    }

    /**
     * Updates payment status and synchronizes with the Membership table.
     * When a payment is marked 'Completed', the membership status should reflect that.
     */
    public boolean updatePaymentStatus(int paymentId, String status, int userId) {
        // 1. Update the payment record itself
        boolean paymentUpdated = paymentDAO.updatePaymentStatus(paymentId, status);
        
        // 2. Business Logic: If payment is successful, update the membership payment_status
        if (paymentUpdated && "Completed".equalsIgnoreCase(status)) {
            // This ensures the UserDashboard and AdminDashboard see the 'Completed' status
            return paymentDAO.syncMembershipPaymentStatus(userId, "Completed");
        }
        
        return paymentUpdated;
    }
}