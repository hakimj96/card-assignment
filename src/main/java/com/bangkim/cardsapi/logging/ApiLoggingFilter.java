package com.bangkim.cardsapi.logging;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

@Component
public class ApiLoggingFilter extends OncePerRequestFilter {

    private static final Logger API_LOG = LoggerFactory.getLogger("API_LOG");
    private static final String REQUEST_ID = "requestId";
    private static final int MAX_BODY_BYTES = 10_000;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        ContentCachingRequestWrapper wrappedRequest = new ContentCachingRequestWrapper(request, MAX_BODY_BYTES);
        ContentCachingResponseWrapper wrappedResponse = new ContentCachingResponseWrapper(response);

        String requestId = UUID.randomUUID().toString();
        MDC.put(REQUEST_ID, requestId);
        wrappedResponse.setHeader("X-Request-Id", requestId);
        long start = System.currentTimeMillis();

        try {
            chain.doFilter(wrappedRequest, wrappedResponse);
        } finally {
            API_LOG.info("REQUEST  {} {} body={}",
                    request.getMethod(),
                    LogSanitizer.forLog(fullPath(request)),
                    LogSanitizer.forLog(toText(wrappedRequest.getContentAsByteArray())));
            API_LOG.info("RESPONSE status={} duration={}ms body={}",
                    wrappedResponse.getStatus(),
                    System.currentTimeMillis() - start,
                    LogSanitizer.forLog(toText(wrappedResponse.getContentAsByteArray())));
            // without this the client gets an empty body
            wrappedResponse.copyBodyToResponse();
            MDC.remove(REQUEST_ID);
        }
    }

    private static String fullPath(HttpServletRequest request) {
        String query = request.getQueryString();
        return query == null ? request.getRequestURI() : request.getRequestURI() + "?" + query;
    }

    private static String toText(byte[] body) {
        return new String(body, StandardCharsets.UTF_8);
    }
}
