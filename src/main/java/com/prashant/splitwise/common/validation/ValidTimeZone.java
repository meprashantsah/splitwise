package com.prashant.splitwise.common.validation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

/**
 * The value must be an IANA time zone ID such as "Asia/Kolkata".
 * Null is considered valid; add @NotBlank if the field is required.
 *
 * <pre>
 * public record RegisterRequest(
 *         &#64;NotBlank &#64;ValidTimeZone String timeZone,
 *         ...) {}
 * </pre>
 */
@Documented
@Constraint(validatedBy = TimeZoneValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidTimeZone {

    String message() default "must be an IANA time zone ID such as 'Asia/Kolkata' or 'America/New_York'";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}