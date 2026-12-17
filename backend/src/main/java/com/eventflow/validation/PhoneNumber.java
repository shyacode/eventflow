package com.eventflow.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = PhoneNumberValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
public @interface PhoneNumber {
    String message() default "must contain 7 to 15 digits and only digits, spaces, +, -, ( or )";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
