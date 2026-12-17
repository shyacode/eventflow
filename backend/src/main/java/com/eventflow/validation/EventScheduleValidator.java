package com.eventflow.validation;

import com.eventflow.dto.request.EventRequest;
import com.eventflow.enums.EventStatus;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.time.LocalDateTime;

public class EventScheduleValidator implements ConstraintValidator<ValidEventSchedule, EventRequest> {
    @Override
    public boolean isValid(EventRequest request, ConstraintValidatorContext context) {
        if (request.status() != EventStatus.UPCOMING || request.eventDate() == null
                || request.eventDate().isAfter(LocalDateTime.now())) {
            return true;
        }
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(context.getDefaultConstraintMessageTemplate())
                .addPropertyNode("eventDate").addConstraintViolation();
        return false;
    }
}
