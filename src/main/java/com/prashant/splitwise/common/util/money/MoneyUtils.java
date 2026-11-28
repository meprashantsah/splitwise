package com.prashant.splitwise.common.util.money;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import java.util.Locale;

/**
 * Currency-aware money helpers. Rules:
 *
 * <ol>
 *   <li>Money is always {@link BigDecimal}, never double/float.</li>
 *   <li>An amount is meaningless without its currency, so every amount column
 *       has a CHAR(3) ISO 4217 currency column next to it.</li>
 *   <li>Decimal places depend on the currency: INR/USD/EUR use 2, JPY/KRW use 0,
 *       KWD/BHD/OMR use 3. Never hardcode 2.</li>
 * </ol>
 */
public final class MoneyUtils {

    /** Banker's rounding: avoids the upward bias of HALF_UP over many operations. */
    public static final RoundingMode ROUNDING = RoundingMode.HALF_EVEN;

    private MoneyUtils() {
    }

    /** Parses an ISO 4217 code like "inr" or "USD", failing with a helpful message. */
    public static Currency parseCurrency(String code) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Currency code is required");
        }
        try {
            return Currency.getInstance(code.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Unknown currency '%s'. Use an ISO 4217 code such as INR, USD or EUR.".formatted(code));
        }
    }

    /**
     * Strict check for API input: exactly three upper-case letters that form
     * a known ISO 4217 code. Keeping input canonical means the database never
     * holds both "inr" and "INR".
     */
    public static boolean isValidCurrency(String code) {
        if (code == null || !code.matches("[A-Z]{3}")) {
            return false;
        }
        try {
            Currency.getInstance(code);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    /** Decimal places for a currency (2 for INR, 0 for JPY, 3 for KWD). */
    public static int fractionDigits(Currency currency) {
        int digits = currency.getDefaultFractionDigits();
        return digits < 0 ? 2 : digits; // -1 for pseudo-currencies like XAU (gold)
    }

    /** Rounds to the currency's precision. */
    public static BigDecimal round(BigDecimal amount, Currency currency) {
        return amount.setScale(fractionDigits(currency), ROUNDING);
    }

    /**
     * True if the amount has no more decimals than the currency allows.
     * Use this to reject input like 10.555 INR or 100.5 JPY with a 400,
     * rather than silently rounding the user's money.
     */
    public static boolean hasValidScale(BigDecimal amount, Currency currency) {
        return amount.stripTrailingZeros().scale() <= fractionDigits(currency);
    }

    public static boolean isPositive(BigDecimal amount) {
        return amount != null && amount.signum() > 0;
    }

    public static boolean isZero(BigDecimal amount) {
        return amount != null && amount.signum() == 0;
    }

    /**
     * Splits {@code total} into {@code parts} shares that add up EXACTLY to the total.
     * Leftover smallest units (paise, cents) go to the first shares.
     *
     * <pre>
     * splitEvenly(100.00 INR, 3) -> [33.34, 33.33, 33.33]   // sums to 100.00
     * splitEvenly(1000 JPY, 3)   -> [334, 333, 333]         // sums to 1000
     * </pre>
     *
     * Naive {@code total / 3} gives 33.33 x 3 = 99.99, and the missing
     * paisa makes group balances drift and never settle to zero.
     */
    public static List<BigDecimal> splitEvenly(BigDecimal total, int parts, Currency currency) {
        if (parts <= 0) {
            throw new IllegalArgumentException("parts must be positive");
        }
        if (total == null || total.signum() < 0) {
            throw new IllegalArgumentException("total must be zero or positive");
        }
        if (!hasValidScale(total, currency)) {
            throw new IllegalArgumentException(
                    "%s allows at most %d decimal places".formatted(currency.getCurrencyCode(), fractionDigits(currency)));
        }

        int scale = fractionDigits(currency);
        BigInteger minorUnits = total.setScale(scale, RoundingMode.UNNECESSARY).unscaledValue();
        BigInteger[] quotientAndRemainder = minorUnits.divideAndRemainder(BigInteger.valueOf(parts));
        BigInteger base = quotientAndRemainder[0];
        int remainder = quotientAndRemainder[1].intValueExact(); // always < parts

        List<BigDecimal> shares = new ArrayList<>(parts);
        for (int i = 0; i < parts; i++) {
            BigInteger share = i < remainder ? base.add(BigInteger.ONE) : base;
            shares.add(new BigDecimal(share, scale));
        }
        return List.copyOf(shares);
    }
}