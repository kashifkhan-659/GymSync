package com.gymsync.bl.domain;

import java.time.LocalDate;

/**
 * One payment for a membership. Creator of Refund. No card details are kept (BR-1). UC-01, UC-09, UC-11.
 */
public class Payment {

    public static final String PENDING = "PENDING";
    public static final String APPROVED = "APPROVED";
    public static final String FAILED = "FAILED";

    private final int paymentId;
    private double amount;
    private String method;
    private LocalDate paymentDate;
    private String status = PENDING;
    private String transactionId;
    private Refund refund;
    private final Membership membership;

    Payment(Membership membership, double amount, String method) {
        this.paymentId = Ids.next("payments");
        this.membership = membership;
        this.amount = amount;
        this.method = method;
        this.paymentDate = LocalDate.now();
    }

    // addition (§11.4): restore constructor, used only by stores (and the seeder for past dates)
    public Payment(int paymentId, Membership membership, double amount, String method, LocalDate paymentDate,
                   String status, String transactionId) {
        this.paymentId = paymentId;
        this.membership = membership;
        this.amount = amount;
        this.method = method;
        this.paymentDate = paymentDate;
        this.status = status;
        this.transactionId = transactionId;
        membership.attach(this);
    }

    // addition (§11.4): used by Refund's restore constructor
    void attach(Refund refund) {
        this.refund = refund;
    }

    public void markApproved(String transactionId) {
        this.transactionId = transactionId;
        this.status = APPROVED;
    }

    /** UC-01 8a: the reason is shown to the user by the controller; only the status is kept. */
    public void markFailed(String reason) {
        this.status = FAILED;
    }

    public Refund createRefund(double amount) {
        refund = new Refund(this, amount);
        return refund;
    }

    public String getTransactionId() {
        return transactionId;
    }

    // addition (§11.4): getters for display and persistence
    public int getPaymentId() {
        return paymentId;
    }

    public double getAmount() {
        return amount;
    }

    public String getMethod() {
        return method;
    }

    public LocalDate getPaymentDate() {
        return paymentDate;
    }

    public String getStatus() {
        return status;
    }

    public Refund getRefund() {
        return refund;
    }

    public Membership getMembership() {
        return membership;
    }
}
