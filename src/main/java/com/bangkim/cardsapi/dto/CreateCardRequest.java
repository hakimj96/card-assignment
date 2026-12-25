package com.bangkim.cardsapi.dto;

import com.bangkim.cardsapi.entity.CardType;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import org.hibernate.validator.constraints.LuhnCheck;

public record CreateCardRequest(
        @NotBlank @Size(max = 100) String cardholderName,
        @NotNull
        @Pattern(regexp = "\\d{13,19}", message = "must be 13 to 19 digits")
        @LuhnCheck(message = "is not a valid card number")
        String cardNumber,
        @NotNull CardType cardType,
        @NotNull @Positive @Digits(integer = 13, fraction = 2) BigDecimal creditLimit) {
}
