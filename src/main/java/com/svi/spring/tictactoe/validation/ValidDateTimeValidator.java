package com.svi.spring.tictactoe.validation;

import com.svi.spring.tictactoe.util.DateUtils;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class ValidDateTimeValidator implements ConstraintValidator<ValidDateTime, String> {

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        return value == null || DateUtils.isValid(value);
    }
}
