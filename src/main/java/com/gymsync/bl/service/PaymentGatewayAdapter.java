package com.gymsync.bl.service;

/**
 * Simulated Payment Gateway (Adapter). Online: approves and returns "TX-..." / "RF-..." ids.
 * Offline (Demo menu): declines with "Payment gateway did not respond" (UC-01 8a, UC-09 10a).
 */
public class PaymentGatewayAdapter implements IPaymentGateway {

    public static final String NO_RESPONSE = "Payment gateway did not respond";

    private String merchantId = "GYMSYNC-001";
    private boolean online = true;
    private int nextNumber = (int) (System.currentTimeMillis() % 900_000) + 100_000;

    @Override
    public PaymentResult processPayment(double amount, String method) {
        if (!online) {
            return new PaymentResult(false, null, NO_RESPONSE);
        }
        authorize(amount, method);
        return new PaymentResult(true, "TX-" + nextNumber++, null);
    }

    @Override
    public PaymentResult processRefund(String transactionId, double amount) {
        if (!online) {
            return new PaymentResult(false, null, NO_RESPONSE);
        }
        refund(transactionId, amount);
        return new PaymentResult(true, "RF-" + nextNumber++, null);
    }

    // addition (§11.9): Demo menu toggle
    public void setOnline(boolean online) {
        this.online = online;
    }

    // addition (§11.9): the Demo menu shows the real state; always true at start-up (not saved)
    public boolean isOnline() {
        return online;
    }

    private void authorize(double amount, String method) {
        System.out.printf("[Gateway %s] authorize %.2f by %s%n", merchantId, amount, method);
    }

    private void refund(String transactionId, double amount) {
        System.out.printf("[Gateway %s] refund %.2f of %s%n", merchantId, amount, transactionId);
    }
}
