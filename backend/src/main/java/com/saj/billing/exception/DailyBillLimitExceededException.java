package com.saj.billing.exception;

public class DailyBillLimitExceededException extends RuntimeException {
    public DailyBillLimitExceededException(String message) {
        super(message);
    }
}

