package com.eventflow.validation;

import static org.assertj.core.api.Assertions.assertThat;

import com.eventflow.dto.request.AttendeeRequest;
import com.eventflow.dto.request.EventRequest;
import com.eventflow.dto.request.VenueRequest;
import com.eventflow.enums.EventStatus;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class RequestValidationTest {
    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    private java.util.List<String> fields(Object request) {
        return validator.validate(request).stream().map(v -> v.getPropertyPath().toString()).toList();
    }

    @Test
    void badEmailAndPhone() {
        assertThat(fields(new AttendeeRequest("A", "nope", "abc"))).contains("email", "contact");
    }

    @Test
    void capacityMustBePositive() {
        assertThat(fields(new VenueRequest("Hall", "Chennai", 0, null))).containsExactly("capacity");
    }

    @Test
    void upcomingEventCannotBeInThePast() {
        var request = new EventRequest("T", null, LocalDateTime.now().minusDays(1), "Tech",
                EventStatus.UPCOMING, 10, 1L, 1L);
        assertThat(fields(request)).containsExactly("eventDate");
    }
}
