package com.eventflow.mapper;

import com.eventflow.dto.response.RegistrationResponse;
import com.eventflow.entity.Registration;
import org.springframework.stereotype.Component;

@Component
public class RegistrationMapper {
    public RegistrationResponse toResponse(Registration r) {
        return new RegistrationResponse(r.getId(), r.getEvent().getId(), r.getEvent().getTitle(),
                r.getAttendee().getId(), r.getAttendee().getName(), r.getAttendee().getEmail(),
                r.getRegisteredAt(), r.getStatus());
    }
}
