package com.gymsync.bl.service;

/**
 * The gateway's answer: approved with a transaction id, or declined with a reason. Created by PaymentGatewayAdapter.
 */
public class PaymentResult {

    private final boolean approved;
    private final String transactionId;
    private final String reason;

    PaymentResult(boolean approved, String transactionId, String reason) {
        this.approved = approved;
        this.transactionId = transactionId;
        this.reason = reason;
    }

    public boolean isApproved() {
        return approved;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public String getReason() {
        return reason;
    }
}
