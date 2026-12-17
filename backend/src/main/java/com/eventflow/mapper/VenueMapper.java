package com.eventflow.mapper;

import com.eventflow.dto.request.VenueRequest;
import com.eventflow.dto.response.VenueResponse;
import com.eventflow.entity.Venue;
import org.springframework.stereotype.Component;

@Component
public class VenueMapper {
    public void apply(VenueRequest request, Venue venue) {
        venue.setName(request.name().trim());
        venue.setLocation(request.location().trim());
        venue.setCapacity(request.capacity());
        venue.setDescription(request.description() == null ? null : request.description().trim());
    }

    public VenueResponse toResponse(Venue v, long eventCount) {
        return new VenueResponse(v.getId(), v.getName(), v.getLocation(), v.getCapacity(), v.getDescription(),
                eventCount, v.getCreatedAt());
    }
}
