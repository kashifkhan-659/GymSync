package com.gymsync.bl.service;

/**
 * The external Payment Gateway as controllers see it (Indirection, Protected Variations). UC-01, UC-09.
 */
public interface IPaymentGateway {

    PaymentResult processPayment(double amount, String method);

    PaymentResult processRefund(String transactionId, double amount);
}
