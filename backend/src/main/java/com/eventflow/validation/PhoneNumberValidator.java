package com.eventflow.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/** Blank values pass; combine with @NotBlank when the field is mandatory. */
public class PhoneNumberValidator implements ConstraintValidator<PhoneNumber, String> {
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) return true;
        long digits = value.chars().filter(Character::isDigit).count();
        return value.matches("[0-9+()\\- ]{7,20}") && digits >= 7 && digits <= 15;
    }
}
