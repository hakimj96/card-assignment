package com.bangkim.cardsapi.client;

import com.bangkim.cardsapi.exception.ThirdPartyApiException;
import com.bangkim.cardsapi.exception.UnsupportedCurrencyException;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

@Component
public class ExchangeRateClient {

    private final RestClient restClient;

    public ExchangeRateClient(RestClient exchangeRateRestClient) {
        this.restClient = exchangeRateRestClient;
    }

    public ExchangeRate getRate(String base, String quote) {
        ExchangeRate rate;
        try {
            rate = restClient.get()
                    .uri("/rate/{base}/{quote}", base, quote)
                    .retrieve()
                    .body(ExchangeRate.class);
        } catch (RestClientResponseException ex) {
            int status = ex.getStatusCode().value();
            if (status == 404 || status == 422) {
                throw new UnsupportedCurrencyException(quote);
            }
            throw new ThirdPartyApiException("Exchange rate API returned status " + status, ex);
        } catch (RestClientException ex) {
            throw new ThirdPartyApiException("Exchange rate API call failed", ex);
        }
        if (rate == null || rate.rate() == null) {
            throw new ThirdPartyApiException("Exchange rate API returned no rate", null);
        }
        return rate;
    }
}
