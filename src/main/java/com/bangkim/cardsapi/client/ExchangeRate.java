package com.bangkim.cardsapi.client;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ExchangeRate(LocalDate date, String base, String quote, BigDecimal rate) {
}
