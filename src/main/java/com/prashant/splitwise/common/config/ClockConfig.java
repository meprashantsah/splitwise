package com.prashant.splitwise.common.config;

import java.time.Clock;
import java.time.Duration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Single source of "now" for the whole app.
 *
 * <ul>
 *   <li>Always UTC, regardless of the server's OS time zone.</li>
 *   <li>Ticks in microseconds, because PostgreSQL TIMESTAMPTZ stores
 *       microseconds while Java can produce nanoseconds. Without this, an
 *       Instant saved and read back would not be equal to the original,
 *       which breaks equality checks and optimistic-locking comparisons.</li>
 * </ul>
 *
 * Services inject {@link Clock} and call {@code Instant.now(clock)} instead of
 * {@code Instant.now()}, so tests can replace it with {@code Clock.fixed(...)}.
 */
@Configuration
public class ClockConfig {

    private static final Duration DB_PRECISION = Duration.ofNanos(1_000); // 1 microsecond

    @Bean
    public Clock clock() {
        return Clock.tick(Clock.systemUTC(), DB_PRECISION);
    }
}