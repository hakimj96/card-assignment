package com.bangkim.cardsapi.logging;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.util.StreamUtils;

public class OutboundLoggingInterceptor implements ClientHttpRequestInterceptor {

    private static final Logger API_LOG = LoggerFactory.getLogger("API_LOG");

    @Override
    public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution)
            throws IOException {

        API_LOG.info("3RD PARTY REQUEST  {} {} body={}",
                request.getMethod(),
                request.getURI(),
                LogSanitizer.forLog(new String(body, StandardCharsets.UTF_8)));

        ClientHttpResponse response = execution.execute(request, body);

        API_LOG.info("3RD PARTY RESPONSE status={} body={}",
                response.getStatusCode().value(),
                LogSanitizer.forLog(StreamUtils.copyToString(response.getBody(), StandardCharsets.UTF_8)));
        return response;
    }
}
