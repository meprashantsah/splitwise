package com.prashant.splitwise.common.util.datetime;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

/**
 * Time handling for a multi-country app, following:
 * <ul>
 *   <li>PostgreSQL wiki "Don't Do This": store moments as TIMESTAMPTZ, never TIMESTAMP.</li>
 *   <li>Google AIP-142: API timestamps are RFC 3339 strings in UTC with "Z";
 *       calendar dates are "YYYY-MM-DD"; input is canonicalized to UTC.</li>
 *   <li>IANA Time Zone Database IDs for user time zones ("Asia/Kolkata").</li>
 * </ul>
 *
 * <h2>Which Java type to use</h2>
 * <table>
 *   <tr><th>Meaning</th><th>Java</th><th>PostgreSQL</th><th>JSON</th></tr>
 *   <tr><td>A moment (createdAt, paidAt)</td><td>Instant</td><td>TIMESTAMPTZ</td><td>"2026-11-28T10:15:30Z"</td></tr>
 *   <tr><td>A calendar day</td><td>LocalDate</td><td>DATE</td><td>"2026-11-28"</td></tr>
 *   <tr><td>A user's time zone</td><td>ZoneId (stored as String)</td><td>VARCHAR(64)</td><td>"Asia/Kolkata"</td></tr>
 * </table>
 * Never use LocalDateTime for moments, and never put ZonedDateTime/OffsetDateTime
 * in DTOs or entities: the backend works in UTC only, and converts to a
 * user's zone only for user-relative questions (see methods below).
 *
 * <p>Never call {@code Instant.now()} or {@code LocalDate.now()} directly;
 * inject {@link Clock} (see ClockConfig) and pass it in.
 */
public final class DateTimeUtils {

    public static final ZoneId UTC = ZoneOffset.UTC;

    /** PostgreSQL TIMESTAMPTZ resolution. */
    public static final ChronoUnit DB_PRECISION = ChronoUnit.MICROS;

    private DateTimeUtils() {
    }

    // ------------------------------------------------------------------
    // Instants
    // ------------------------------------------------------------------

    /**
     * Truncates an Instant to what PostgreSQL can store. Use on client-supplied
     * timestamps before saving or comparing. Truncation (not rounding) is used
     * because rounding can roll a value over into the next second, minute, or day.
     */
    public static Instant toDbPrecision(Instant instant) {
        return instant == null ? null : instant.truncatedTo(DB_PRECISION);
    }

    // ------------------------------------------------------------------
    // Zone IDs
    // ------------------------------------------------------------------

    /**
     * True only for IANA region IDs like "Europe/London" (plus "UTC").
     * Raw offsets like "+05:30" are rejected: an offset doesn't follow
     * daylight-saving changes, so times would drift by an hour for half
     * the year in the US, Europe, Australia, etc.
     */
    public static boolean isValidZoneId(String zoneId) {
        return zoneId != null && ZoneId.getAvailableZoneIds().contains(zoneId);
    }

    /** Parses user input, failing with a helpful message (mapped to 400). */
    public static ZoneId parseZoneId(String zoneId) {
        if (!isValidZoneId(zoneId)) {
            throw new IllegalArgumentException(
                    "Invalid time zone '%s'. Use an IANA zone ID such as 'Asia/Kolkata' or 'America/New_York'."
                            .formatted(zoneId));
        }
        return ZoneId.of(zoneId);
    }

    /**
     * Lenient variant for values already in the database: falls back to UTC.
     * A zone can disappear or be renamed in a future tzdata update, and that
     * must never crash a request.
     */
    public static ZoneId zoneOrUtc(String zoneId) {
        return isValidZoneId(zoneId) ? ZoneId.of(zoneId) : UTC;
    }

    // ------------------------------------------------------------------
    // "Today" from the user's point of view
    // ------------------------------------------------------------------

    /**
     * Today's date in the user's zone. At 02:00 on 29 Nov in India it is
     * still 28 Nov in UTC; using the server's date would wrongly reject an
     * expense dated 29 Nov as "in the future".
     */
    public static LocalDate today(ZoneId userZone, Clock clock) {
        return LocalDate.now(clock.withZone(userZone));
    }

    public static boolean isInFuture(LocalDate date, ZoneId userZone, Clock clock) {
        return date.isAfter(today(userZone, clock));
    }

    public static boolean isInFuture(Instant instant, Clock clock) {
        return instant.isAfter(Instant.now(clock));
    }

    // ------------------------------------------------------------------
    // Converting stored instants for a user
    // ------------------------------------------------------------------

    public static ZonedDateTime toUserTime(Instant instant, ZoneId userZone) {
        return instant.atZone(userZone);
    }

    /** The calendar day an instant falls on for this user. */
    public static LocalDate toUserDate(Instant instant, ZoneId userZone) {
        return instant.atZone(userZone).toLocalDate();
    }

    /**
     * Human-readable text for emails and push notifications only, e.g.
     * "28-Nov-2026, 4:15:26 pm" (en-IN) or "Nov 28, 2026, 5:45:26 AM" (en-US).
     * JSON APIs return the raw Instant and let the client format it.
     */
    public static String formatForUser(Instant instant, ZoneId userZone, Locale locale) {
        return DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM)
                .withLocale(locale)
                .withZone(userZone)
                .format(instant);
    }

    // ------------------------------------------------------------------
    // Ranges for filtering TIMESTAMPTZ columns by the user's calendar
    // ------------------------------------------------------------------

    /**
     * First instant of a date in the user's zone. Uses atStartOfDay(zone),
     * not atTime(00:00), because some zones skip midnight on DST change days.
     */
    public static Instant startOfDay(LocalDate date, ZoneId userZone) {
        return date.atStartOfDay(userZone).toInstant();
    }

    /** All instants that fall on {@code date} for this user. */
    public static DateRange dayRange(LocalDate date, ZoneId userZone) {
        return new DateRange(startOfDay(date, userZone), startOfDay(date.plusDays(1), userZone));
    }

    /** All instants that fall in {@code month} for this user, e.g. monthly summaries. */
    public static DateRange monthRange(YearMonth month, ZoneId userZone) {
        return new DateRange(
                startOfDay(month.atDay(1), userZone),
                startOfDay(month.plusMonths(1).atDay(1), userZone));
    }

    /** Inclusive calendar range [from, to] for this user, e.g. a date filter in the UI. */
    public static DateRange range(LocalDate fromInclusive, LocalDate toInclusive, ZoneId userZone) {
        if (toInclusive.isBefore(fromInclusive)) {
            throw new IllegalArgumentException("'to' date must not be before 'from' date");
        }
        return new DateRange(startOfDay(fromInclusive, userZone), startOfDay(toInclusive.plusDays(1), userZone));
    }
}