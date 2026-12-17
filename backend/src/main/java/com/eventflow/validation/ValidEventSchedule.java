package com.eventflow.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = EventScheduleValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidEventSchedule {
    String message() default "must be in the future for an UPCOMING event";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
