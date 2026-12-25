package com.bangkim.cardsapi.dto;

import com.bangkim.cardsapi.entity.CardStatus;
import com.bangkim.cardsapi.entity.CardType;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record UpdateCardRequest(
        @NotBlank @Size(max = 100) String cardholderName,
        @NotNull CardType cardType,
        @NotNull CardStatus status,
        @NotNull @Positive @Digits(integer = 13, fraction = 2) BigDecimal creditLimit) {
}
