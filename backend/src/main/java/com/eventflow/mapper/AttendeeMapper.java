package com.eventflow.mapper;

import com.eventflow.dto.request.AttendeeRequest;
import com.eventflow.dto.response.AttendeeResponse;
import com.eventflow.entity.Attendee;
import org.springframework.stereotype.Component;

@Component
public class AttendeeMapper {
    public void apply(AttendeeRequest request, Attendee attendee) {
        attendee.setName(request.name().trim());
        attendee.setEmail(request.email().trim().toLowerCase());
        attendee.setContact(request.contact().trim());
    }

    public AttendeeResponse toResponse(Attendee a, long eventCount) {
        return new AttendeeResponse(a.getId(), a.getName(), a.getEmail(), a.getContact(), eventCount, a.getCreatedAt());
    }
}
