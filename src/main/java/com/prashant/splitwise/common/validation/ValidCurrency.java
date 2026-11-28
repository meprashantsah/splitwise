package com.prashant.splitwise.common.validation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

/**
 * The value must be an ISO 4217 currency code such as "INR" or "USD".
 * Null is considered valid; add @NotBlank if the field is required.
 */
@Documented
@Constraint(validatedBy = CurrencyValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidCurrency {

    String message() default "must be an ISO 4217 currency code such as 'INR' or 'USD'";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}