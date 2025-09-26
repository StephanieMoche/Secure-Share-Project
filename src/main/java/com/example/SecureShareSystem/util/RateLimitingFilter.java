package com.example.SecureShareSystem.util;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateLimitingFilter extends OncePerRequestFilter {

    private final Map<String, Map<String, Bucket>> cache = new ConcurrentHashMap<>();

    private Bucket resolveBucket(String ip, String path) {
        // normalize path (strip query params)
        if (path.contains("?")) {
            path = path.substring(0, path.indexOf("?"));
        }

        // per-IP map of buckets
        Map<String, Bucket> bucketsByPath = cache.computeIfAbsent(ip, k -> new ConcurrentHashMap<>());

        return bucketsByPath.computeIfAbsent(path, p -> {
            if (p.equals("/auth/login")) {
                // 5 requests per minute
                Bandwidth limit = Bandwidth.classic(5, Refill.greedy(5, Duration.ofMinutes(1)));
                return Bucket.builder().addLimit(limit).build();

            } else if (p.equals("/auth/verify-totp")) {
                // 10 requests per 10 minutes
                Bandwidth limit = Bandwidth.classic(10, Refill.greedy(10, Duration.ofMinutes(10)));
                return Bucket.builder().addLimit(limit).build();

            } else {
                // global fallback: 100 per minute
                Bandwidth limit = Bandwidth.classic(100, Refill.greedy(100, Duration.ofMinutes(1)));
                return Bucket.builder().addLimit(limit).build();
            }
        });
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String ip = request.getRemoteAddr();
        String path = request.getRequestURI();

        Bucket bucket = resolveBucket(ip, path);

        if (bucket.tryConsume(1)) {
            filterChain.doFilter(request, response);
        } else {
            response.setStatus(429);
            response.getWriter().write("Rate limit exceeded");
        }
    }
}