package com.gymsync.bl.domain;

import java.time.LocalDate;

/**
 * Money returned when a membership is cancelled (BR-8). PAID, or PENDING when the gateway
 * rejects or does not answer (UC-09 10a).
 */
public class Refund {

    public static final String PENDING = "PENDING";
    public static final String PAID = "PAID";

    private final int refundId;
    private double amount;
    private LocalDate refundDate;
    private String status = PENDING;
    private final Payment payment;

    Refund(Payment payment, double amount) {
        this.refundId = Ids.next("refunds");
        this.payment = payment;
        this.amount = amount;
        this.refundDate = LocalDate.now();
    }

    // addition (§11.4): restore constructor, used only by stores
    public Refund(int refundId, Payment payment, double amount, LocalDate refundDate, String status) {
        this.refundId = refundId;
        this.payment = payment;
        this.amount = amount;
        this.refundDate = refundDate;
        this.status = status;
        payment.attach(this);
    }

    /** The diagram keeps no transaction id on Refund; the parameter is accepted and not stored. */
    public void markPaid(String transactionId) {
        status = PAID;
    }

    public void markPending() {
        status = PENDING;
    }

    // addition (§11.4): getters for display and persistence
    public int getRefundId() {
        return refundId;
    }

    public double getAmount() {
        return amount;
    }

    public LocalDate getRefundDate() {
        return refundDate;
    }

    public String getStatus() {
        return status;
    }
}
