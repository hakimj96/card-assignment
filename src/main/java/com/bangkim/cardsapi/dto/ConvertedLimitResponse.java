package com.bangkim.cardsapi.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ConvertedLimitResponse(
        Long cardId,
        BigDecimal creditLimit,
        String baseCurrency,
        String targetCurrency,
        BigDecimal exchangeRate,
        LocalDate rateDate,
        BigDecimal convertedLimit) {
}
