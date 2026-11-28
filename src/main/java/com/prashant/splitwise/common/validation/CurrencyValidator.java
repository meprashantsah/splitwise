package com.prashant.splitwise.common.validation;


import com.prashant.splitwise.common.util.money.MoneyUtils;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class CurrencyValidator implements ConstraintValidator<ValidCurrency, String> {

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        return value == null || MoneyUtils.isValidCurrency(value);
    }
}