package com.prashant.splitwise.common.validation;

import com.prashant.splitwise.common.util.datetime.DateTimeUtils;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class TimeZoneValidator implements ConstraintValidator<ValidTimeZone, String> {

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        return value == null || DateTimeUtils.isValidZoneId(value);
    }
}