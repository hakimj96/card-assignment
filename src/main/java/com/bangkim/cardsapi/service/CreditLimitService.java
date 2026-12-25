package com.bangkim.cardsapi.service;

import com.bangkim.cardsapi.client.ExchangeRate;
import com.bangkim.cardsapi.client.ExchangeRateClient;
import com.bangkim.cardsapi.dto.CardResponse;
import com.bangkim.cardsapi.dto.ConvertedLimitResponse;
import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.stereotype.Service;

@Service
public class CreditLimitService {

    private static final String BASE_CURRENCY = "MYR";

    private final CardService cardService;
    private final ExchangeRateClient exchangeRateClient;

    public CreditLimitService(CardService cardService, ExchangeRateClient exchangeRateClient) {
        this.cardService = cardService;
        this.exchangeRateClient = exchangeRateClient;
    }

    // no @Transactional here, don't hold a db connection while waiting for the rate api
    public ConvertedLimitResponse convert(Long cardId, String targetCurrency) {
        CardResponse card = cardService.getById(cardId);
        ExchangeRate rate = exchangeRateClient.getRate(BASE_CURRENCY, targetCurrency);
        BigDecimal converted = card.creditLimit()
                .multiply(rate.rate())
                .setScale(2, RoundingMode.HALF_UP);

        return new ConvertedLimitResponse(
                card.id(),
                card.creditLimit(),
                BASE_CURRENCY,
                targetCurrency,
                rate.rate(),
                rate.date(),
                converted);
    }
}
