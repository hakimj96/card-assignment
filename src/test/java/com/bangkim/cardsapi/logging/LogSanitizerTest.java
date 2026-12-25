package com.bangkim.cardsapi.logging;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class LogSanitizerTest {

    @Test
    void masksAllButLastFourDigits() {
        assertThat(LogSanitizer.maskCardNumbers("{\"cardNumber\":\"4111111111111111\"}"))
                .isEqualTo("{\"cardNumber\":\"************1111\"}");
    }

    @Test
    void masksCardNumbersWithSeparators() {
        assertThat(LogSanitizer.maskCardNumbers("4111-1111 1111-1111")).isEqualTo("************1111");
    }

    @Test
    void leavesOtherNumbersAlone() {
        String text = "{\"creditLimit\":5000.00,\"createdAt\":\"2026-12-23T18:50:12.123456\"}";
        assertThat(LogSanitizer.maskCardNumbers(text)).isEqualTo(text);
    }

    @Test
    void putsLogTextOnOneLine() {
        assertThat(LogSanitizer.forLog("a\r\n  b")).isEqualTo("a b");
    }
}
