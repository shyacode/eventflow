package com.eventflow.mapper;

import com.eventflow.dto.request.OrganizerRequest;
import com.eventflow.dto.response.OrganizerResponse;
import com.eventflow.entity.Organizer;
import org.springframework.stereotype.Component;

@Component
public class OrganizerMapper {
    public void apply(OrganizerRequest request, Organizer organizer) {
        organizer.setName(request.name().trim());
        organizer.setEmail(request.email().trim().toLowerCase());
        organizer.setOrganization(request.organization().trim());
        organizer.setPhone(request.phone() == null || request.phone().isBlank() ? null : request.phone().trim());
    }

    public OrganizerResponse toResponse(Organizer o, long eventCount) {
        return new OrganizerResponse(o.getId(), o.getName(), o.getEmail(), o.getOrganization(), o.getPhone(),
                eventCount, o.getCreatedAt());
    }
}
