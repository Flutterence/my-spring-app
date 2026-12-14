package com.example.TestHelllo.filters;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Order(2)
public class Lab16RateLimitFilter implements Filter {

    private static final int MAX_REQUESTS = 100;
    private static final long WINDOW_MS = 60_000;


    private final Map<String, long[]> requestCounts = new ConcurrentHashMap<>();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String clientIp = getClientIp(httpRequest);
        long currentTime = System.currentTimeMillis();


        long[] record = requestCounts.computeIfAbsent(clientIp,
                k -> new long[]{0, currentTime});

        synchronized (record) {

            if (currentTime - record[1] > WINDOW_MS) {
                record[0] = 0;
                record[1] = currentTime;
            }

            record[0]++;


            if (record[0] > MAX_REQUESTS) {
                httpResponse.setStatus(429);
                httpResponse.setContentType("application/json;charset=UTF-8");
                httpResponse.setHeader("X-RateLimit-Limit", String.valueOf(MAX_REQUESTS));
                httpResponse.setHeader("X-RateLimit-Remaining", "0");
                httpResponse.setHeader("X-RateLimit-Reset",
                        String.valueOf((record[1] + WINDOW_MS) / 1000));
                httpResponse.getWriter().write(
                        "{\"error\":\"Слишком много запросов. Попробуйте позже.\",\"status\":429}");
                return;
            }


            httpResponse.setHeader("X-RateLimit-Limit", String.valueOf(MAX_REQUESTS));
            httpResponse.setHeader("X-RateLimit-Remaining",
                    String.valueOf(MAX_REQUESTS - record[0]));
        }

        chain.doFilter(request, response);
    }


    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isBlank()) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}