package com.bangkim.cardsapi.exception;

public class UnsupportedCurrencyException extends RuntimeException {

    public UnsupportedCurrencyException(String currency) {
        super("Currency " + currency + " is not supported");
    }
}
