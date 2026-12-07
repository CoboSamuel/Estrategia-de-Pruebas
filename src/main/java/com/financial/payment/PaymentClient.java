package com.financial.payment;

public interface PaymentClient {

    PaymentAuthorizationResponse authorize(PaymentAuthorizationRequest request);
}
