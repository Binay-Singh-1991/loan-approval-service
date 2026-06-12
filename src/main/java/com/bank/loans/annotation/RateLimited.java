package com.bank.loans.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation to mark controller methods that should be rate limited.
 *
 * Example: @RateLimited(requests = 10, duration = "1m")
 */
@Documented
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface RateLimited {
    /**
     * Number of requests allowed in the duration window.
     */
    int requests() default 10;

    /**
     * Duration string for the refill period. Supported formats: "1m", "30s", "500ms".
     */
    String duration() default "1m";
}

