package com.financial.payment;

public final class PaymentProviderException extends RuntimeException {

    private final int statusCode;

    public PaymentProviderException(String message, int statusCode) {
        super(message);
        this.statusCode = statusCode;
    }

    public PaymentProviderException(String message, int statusCode, Throwable cause) {
        super(message, cause);
        this.statusCode = statusCode;
    }

    public int getStatusCode() {
        return statusCode;
    }
}
