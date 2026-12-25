package com.bangkim.cardsapi.exception;

public class CardNotFoundException extends RuntimeException {

    public CardNotFoundException(Long id) {
        super("Card " + id + " not found");
    }
}
