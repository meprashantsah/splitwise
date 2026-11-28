package com.prashant.splitwise.common.util.datetime;

import java.time.Instant;
import java.util.Objects;

/**
 * A half-open time range: [start, endExclusive).
 *
 * <p>Query with {@code created_at >= :start AND created_at < :endExclusive}.
 * Never use BETWEEN with timestamps: it includes the end, so a row stamped
 * exactly at midnight would appear in two consecutive days.
 */
public record DateRange(Instant start, Instant endExclusive) {

    public DateRange {
        Objects.requireNonNull(start, "start must not be null");
        Objects.requireNonNull(endExclusive, "endExclusive must not be null");
        if (!endExclusive.isAfter(start)) {
            throw new IllegalArgumentException("endExclusive must be after start");
        }
    }

    public boolean contains(Instant instant) {
        return !instant.isBefore(start) && instant.isBefore(endExclusive);
    }
}