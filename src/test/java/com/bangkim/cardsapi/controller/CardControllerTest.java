package com.bangkim.cardsapi.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bangkim.cardsapi.client.ExchangeRate;
import com.bangkim.cardsapi.client.ExchangeRateClient;
import com.bangkim.cardsapi.entity.Card;
import com.bangkim.cardsapi.entity.CardType;
import com.bangkim.cardsapi.exception.ThirdPartyApiException;
import com.bangkim.cardsapi.repository.CardRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class CardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CardRepository cardRepository;

    @MockitoBean
    private ExchangeRateClient exchangeRateClient;

    @Test
    void createStoresOnlyTheMaskedCardNumber() throws Exception {
        mockMvc.perform(post("/api/v1/cards").contentType(MediaType.APPLICATION_JSON).content("""
                        {"cardholderName":"Ali","cardNumber":"4111111111111111","cardType":"GOLD","creditLimit":5000}
                        """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(header().exists("X-Request-Id"))
                .andExpect(jsonPath("$.maskedCardNumber").value("************1111"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void createRejectsInvalidInput() throws Exception {
        mockMvc.perform(post("/api/v1/cards").contentType(MediaType.APPLICATION_JSON).content("""
                        {"cardholderName":"","cardNumber":"4111111111111112","cardType":"GOLD","creditLimit":-1}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.cardholderName").exists())
                .andExpect(jsonPath("$.errors.cardNumber").exists())
                .andExpect(jsonPath("$.errors.creditLimit").exists());
    }

    @Test
    void updateChangesTheCard() throws Exception {
        Long id = saveCard("Ali").getId();
        mockMvc.perform(put("/api/v1/cards/" + id).contentType(MediaType.APPLICATION_JSON).content("""
                        {"cardholderName":"Abu","cardType":"PLATINUM","status":"BLOCKED","creditLimit":8000}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cardholderName").value("Abu"))
                .andExpect(jsonPath("$.status").value("BLOCKED"));
    }

    @Test
    void unknownCardReturns404() throws Exception {
        mockMvc.perform(get("/api/v1/cards/999999")).andExpect(status().isNotFound());
    }

    @Test
    void listReturnsTenRecordsPerPage() throws Exception {
        for (int i = 1; i <= 12; i++) {
            saveCard("Customer " + i);
        }
        mockMvc.perform(get("/api/v1/cards"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(10))
                .andExpect(jsonPath("$.totalElements").value(12))
                .andExpect(jsonPath("$.totalPages").value(2));
        mockMvc.perform(get("/api/v1/cards?page=2"))
                .andExpect(jsonPath("$.content.length()").value(2));
    }

    @Test
    void pageZeroIsRejected() throws Exception {
        mockMvc.perform(get("/api/v1/cards?page=0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.page").value("must be greater than or equal to 1"));
    }

    @Test
    void createExplainsInvalidCardType() throws Exception {
        mockMvc.perform(post("/api/v1/cards").contentType(MediaType.APPLICATION_JSON).content("""
                        {"cardholderName":"Ali","cardNumber":"4111111111111111","cardType":"VISA PLATINUM","creditLimit":5000}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.cardType").value("must be one of CLASSIC, GOLD, PLATINUM"));
    }

    @Test
    void numbersAreRejectedForCardTypeAndStatus() throws Exception {
        for (String number : new String[] {"1", "\"1\""}) {
            mockMvc.perform(post("/api/v1/cards").contentType(MediaType.APPLICATION_JSON).content("""
                            {"cardholderName":"Ali","cardNumber":"4111111111111111","cardType":%s,"creditLimit":5000}
                            """.formatted(number)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors.cardType").value("must be one of CLASSIC, GOLD, PLATINUM"));
            mockMvc.perform(put("/api/v1/cards/1").contentType(MediaType.APPLICATION_JSON).content("""
                            {"cardholderName":"Ali","cardType":"GOLD","status":%s,"creditLimit":5000}
                            """.formatted(number)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors.status").value("must be one of ACTIVE, BLOCKED, CLOSED"));
        }
    }

    @Test
    void createExplainsNonNumericLimit() throws Exception {
        mockMvc.perform(post("/api/v1/cards").contentType(MediaType.APPLICATION_JSON).content("""
                        {"cardholderName":"Ali","cardNumber":"4111111111111111","cardType":"GOLD","creditLimit":"abc"}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.creditLimit").value("must be a number"));
    }

    @Test
    void createReportsEveryBrokenRuleForAField() throws Exception {
        mockMvc.perform(post("/api/v1/cards").contentType(MediaType.APPLICATION_JSON).content("""
                        {"cardholderName":"Ali","cardNumber":"123","cardType":"GOLD","creditLimit":5000}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.cardNumber")
                        .value("is not a valid card number; must be 13 to 19 digits"));
    }

    @Test
    void createExplainsMalformedOrMissingBody() throws Exception {
        for (String body : new String[] {"", "{\"cardholderName\":", "[]"}) {
            mockMvc.perform(post("/api/v1/cards").contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.detail").value("Request body is missing or is not a valid JSON object"));
        }
    }

    @Test
    void updateExplainsInvalidStatus() throws Exception {
        mockMvc.perform(put("/api/v1/cards/1").contentType(MediaType.APPLICATION_JSON).content("""
                        {"cardholderName":"Ali","cardType":"GOLD","status":"FROZEN","creditLimit":5000}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.status").value("must be one of ACTIVE, BLOCKED, CLOSED"));
    }

    @Test
    void nonNumericIdAndPageAreExplained() throws Exception {
        mockMvc.perform(get("/api/v1/cards/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.id").value("must be a whole number"));
        mockMvc.perform(get("/api/v1/cards?page=abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.page").value("must be a whole number"));
    }

    @Test
    void lowercaseCurrencyIsExplained() throws Exception {
        mockMvc.perform(get("/api/v1/cards/1/converted-limit?currency=usd"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.currency").value("must be a 3-letter code such as USD"));
    }

    @Test
    void convertsLimitWithThirdPartyRate() throws Exception {
        Long id = saveCard("Ali").getId();
        when(exchangeRateClient.getRate("MYR", "USD"))
                .thenReturn(new ExchangeRate(LocalDate.of(2026, 11, 3), "MYR", "USD", new BigDecimal("0.24592")));

        mockMvc.perform(get("/api/v1/cards/" + id + "/converted-limit?currency=USD"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.convertedLimit").value(1229.60));
    }

    @Test
    void thirdPartyFailureReturns502() throws Exception {
        Long id = saveCard("Ali").getId();
        when(exchangeRateClient.getRate("MYR", "USD")).thenThrow(new ThirdPartyApiException("down", null));

        mockMvc.perform(get("/api/v1/cards/" + id + "/converted-limit?currency=USD"))
                .andExpect(status().isBadGateway());
    }

    private Card saveCard(String name) {
        return cardRepository.save(new Card(name, "************1111", CardType.GOLD, new BigDecimal("5000.00")));
    }
}
