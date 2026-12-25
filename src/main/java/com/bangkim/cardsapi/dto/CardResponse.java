package com.bangkim.cardsapi.dto;

import com.bangkim.cardsapi.entity.Card;
import com.bangkim.cardsapi.entity.CardStatus;
import com.bangkim.cardsapi.entity.CardType;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CardResponse(
        Long id,
        String cardholderName,
        String maskedCardNumber,
        CardType cardType,
        CardStatus status,
        BigDecimal creditLimit,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {

    public static CardResponse from(Card card) {
        return new CardResponse(
                card.getId(),
                card.getCardholderName(),
                card.getMaskedCardNumber(),
                card.getCardType(),
                card.getStatus(),
                card.getCreditLimit(),
                card.getCreatedAt(),
                card.getUpdatedAt());
    }
}
