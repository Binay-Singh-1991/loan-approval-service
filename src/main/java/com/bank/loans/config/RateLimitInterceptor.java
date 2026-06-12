package com.bank.loans.config;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Bucket4j;
import io.github.bucket4j.ConsumptionProbe;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.method.HandlerMethod;
import com.bank.loans.annotation.RateLimited;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Interceptor that enforces a per-IP per-method token-bucket rate limit using Bucket4j.
 * Methods are rate-limited only when annotated with {@link com.bank.loans.annotation.RateLimited}.
 */
@Component
public class RateLimitInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(RateLimitInterceptor.class);

    private final ConcurrentMap<String, Bucket> buckets = new ConcurrentHashMap<>();

    private final int defaultCapacity;
    private final Duration defaultDuration;

    /**
     * Default constructor uses 10 requests per 1 minute.
     */
    public RateLimitInterceptor() {
        this(10, Duration.ofMinutes(1));
    }

    /**
     * Constructor for tests or custom configuration.
     *
     * @param capacity default maximum tokens in bucket
     * @param refillDuration default refill duration for the simple bandwidth
     */
    public RateLimitInterceptor(int capacity, Duration refillDuration) {
        this.defaultCapacity = capacity;
        this.defaultDuration = refillDuration;
    }

    private Bucket resolveBucket(String key, Bandwidth limit) {
        return buckets.computeIfAbsent(key, k -> Bucket4j.builder().addLimit(limit).build());
    }

    private String extractClientIp(HttpServletRequest request) {
        String xff = request.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) {
            return xff.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // Only enforce rate limit if the handler method is annotated with @RateLimited
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }

        RateLimited rl = handlerMethod.getMethodAnnotation(RateLimited.class);
        if (rl == null) {
            return true; // no rate limit on this handler
        }

        String clientIp = extractClientIp(request);
        // use method identifier so limits are per-IP per-method
        String methodId = handlerMethod.getMethod().getDeclaringClass().getName() + "#" + handlerMethod.getMethod().getName();
        String key = clientIp + ":" + methodId;
        log.info("Rate limiting check for key: {}", key);

        int requests = rl.requests() > 0 ? rl.requests() : defaultCapacity;
        Duration duration = parseDurationOrDefault(rl.duration(), defaultDuration);
        Bandwidth limit = Bandwidth.simple(requests, duration);

        Bucket bucket = resolveBucket(key, limit);
        ConsumptionProbe probe = bucket.tryConsumeAndReturnRemaining(1);
        if (probe.isConsumed()) {
            response.setHeader("X-RateLimit-Limit", String.valueOf(requests));
            response.setHeader("X-RateLimit-Remaining", String.valueOf(probe.getRemainingTokens()));
            return true;
        } else {
            long waitForRefillSeconds = probe.getNanosToWaitForRefill() / 1_000_000_000L + 1;
            response.setHeader("Retry-After", String.valueOf(waitForRefillSeconds));
            response.setStatus(429);
            return false;
        }
    }

    private Duration parseDurationOrDefault(String s, Duration def) {
        if (s == null || s.isBlank()) return def;
        s = s.trim().toLowerCase();
        try {
            if (s.endsWith("ms")) {
                long v = Long.parseLong(s.substring(0, s.length() - 2));
                return Duration.ofMillis(v);
            }
            if (s.endsWith("s")) {
                long v = Long.parseLong(s.substring(0, s.length() - 1));
                return Duration.ofSeconds(v);
            }
            if (s.endsWith("m")) {
                long v = Long.parseLong(s.substring(0, s.length() - 1));
                return Duration.ofMinutes(v);
            }
            if (s.endsWith("h")) {
                long v = Long.parseLong(s.substring(0, s.length() - 1));
                return Duration.ofHours(v);
            }
            // fallback to seconds parse
            long v = Long.parseLong(s);
            return Duration.ofSeconds(v);
        } catch (Exception e) {
            log.warn("Unable to parse duration '{}', using default {}", s, def);
            return def;
        }
    }
}
