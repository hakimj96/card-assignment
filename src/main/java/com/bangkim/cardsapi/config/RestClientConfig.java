package com.bangkim.cardsapi.config;

import com.bangkim.cardsapi.logging.OutboundLoggingInterceptor;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.BufferingClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Bean
    public RestClient exchangeRateRestClient(
            @Value("${exchange-rate.base-url}") String baseUrl,
            @Value("${exchange-rate.connect-timeout}") Duration connectTimeout,
            @Value("${exchange-rate.read-timeout}") Duration readTimeout) {

        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(connectTimeout);
        factory.setReadTimeout(readTimeout);

        return RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(new BufferingClientHttpRequestFactory(factory))
                .requestInterceptor(new OutboundLoggingInterceptor())
                .build();
    }
}
